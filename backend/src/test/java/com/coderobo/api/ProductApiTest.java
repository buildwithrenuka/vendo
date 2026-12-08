package com.coderobo.api;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.coderobo.deployment.repository.DeploymentRepository;
import com.coderobo.editor.service.EditorService;
import com.coderobo.membership.entity.WorkspaceMember;
import com.coderobo.membership.entity.WorkspaceRole;
import com.coderobo.membership.repository.WorkspaceMemberRepository;
import com.coderobo.security.token.InternalTokenService;
import com.coderobo.user.repository.UserProfileRepository;
import com.jayway.jsonpath.JsonPath;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class ProductApiTest {

	private static final String DEPLOYMENT_SECRET = "test-only-deployment-webhook-secret";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InternalTokenService tokens;

	@Autowired
	private UserProfileRepository profiles;

	@Autowired
	private WorkspaceMemberRepository workspaceMembers;

	@Autowired
	private DeploymentRepository deployments;

	@Autowired
	private EditorService editor;

	@Test
	void coversTheApprovedApiAndSecurityGates() throws Exception {
		String ownerEmail = "owner-" + UUID.randomUUID() + "@example.com";
		String owner = tokens.issue("auth-" + UUID.randomUUID(), ownerEmail, "Owner");
		String workspaceId = id(mockMvc.perform(post("/api/v1/workspaces")
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Product Lab\",\"slug\":\"lab-" + UUID.randomUUID().toString().substring(0, 8) + "\"}"))
				.andExpect(status().isCreated())
				.andReturn());

		mockMvc.perform(patch("/api/v1/workspaces/" + workspaceId)
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Product Lab Renamed\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.name").value("Product Lab Renamed"));
		mockMvc.perform(get("/api/v1/workspaces/" + workspaceId + "/members").header("Authorization", "Bearer " + owner))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[0].role").value("WORKSPACE_OWNER"));

		String projectId = id(mockMvc.perform(post("/api/v1/workspaces/" + workspaceId + "/projects")
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Billing\",\"description\":\"Invoices\"}"))
				.andExpect(status().isCreated())
				.andReturn());

		String outsider = tokens.issue("auth-" + UUID.randomUUID(), "outsider-" + UUID.randomUUID() + "@example.com", "Outsider");
		mockMvc.perform(get("/api/v1/projects/" + projectId).header("Authorization", "Bearer " + outsider))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("PROJECT_ACCESS_DENIED"));
		mockMvc.perform(get("/api/v1/projects").header("Authorization", "Bearer " + outsider))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[?(@.id == '" + projectId + "')]").isEmpty());

		String workspaceOnlyEmail = "member-" + UUID.randomUUID() + "@example.com";
		String workspaceOnly = tokens.issue("auth-" + UUID.randomUUID(), workspaceOnlyEmail, "Member");
		mockMvc.perform(post("/api/v1/workspaces")
				.header("Authorization", "Bearer " + workspaceOnly)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Other\",\"slug\":\"other-" + UUID.randomUUID().toString().substring(0, 8) + "\"}"))
				.andExpect(status().isCreated());
		UUID workspaceOnlyId = profiles.findByBetterAuthUserId(subjectOf(workspaceOnly)).orElseThrow().getId();
		workspaceMembers.save(WorkspaceMember.create(UUID.fromString(workspaceId), workspaceOnlyId, WorkspaceRole.WORKSPACE_ADMIN));
		mockMvc.perform(get("/api/v1/projects/" + projectId).header("Authorization", "Bearer " + workspaceOnly))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("PROJECT_ACCESS_DENIED"));
		mockMvc.perform(get("/api/v1/projects").header("Authorization", "Bearer " + workspaceOnly))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[?(@.id == '" + projectId + "')]").isEmpty());

		String customerEmail = "customer-" + UUID.randomUUID() + "@example.com";
		String inviteToken = invite(owner, projectId, customerEmail, "CUSTOMER");
		String customer = tokens.issue("auth-" + UUID.randomUUID(), customerEmail, "Customer");
		mockMvc.perform(get("/api/v1/invitations/" + inviteToken).header("Authorization", "Bearer " + customer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.role").value("CUSTOMER"));
		mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept").header("Authorization", "Bearer " + customer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.role").value("CUSTOMER"));

		String otherCustomerEmail = "other-customer-" + UUID.randomUUID() + "@example.com";
		String otherInvite = invite(owner, projectId, otherCustomerEmail, "CUSTOMER");
		String otherCustomer = tokens.issue("auth-" + UUID.randomUUID(), otherCustomerEmail, "Other Customer");
		mockMvc.perform(post("/api/v1/invitations/" + otherInvite + "/accept").header("Authorization", "Bearer " + otherCustomer))
				.andExpect(status().isOk());

		String feedbackId = id(mockMvc.perform(post("/api/v1/projects/" + projectId + "/feedback")
				.header("Authorization", "Bearer " + customer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Export fails\",\"description\":\"The export button does nothing.\",\"type\":\"BUG\",\"priority\":\"HIGH\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.referenceCode").exists())
				.andExpect(jsonPath("$.data.status").value("SUBMITTED"))
				.andReturn());
		mockMvc.perform(get("/api/v1/feedback/" + feedbackId).header("Authorization", "Bearer " + otherCustomer))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FEEDBACK_ACCESS_DENIED"));

		String developerEmail = "dev-" + UUID.randomUUID() + "@example.com";
		String developerInvite = invite(owner, projectId, developerEmail, "DEVELOPER");
		String developer = tokens.issue("auth-" + UUID.randomUUID(), developerEmail, "Developer");
		mockMvc.perform(post("/api/v1/invitations/" + developerInvite + "/accept").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk());
		mockMvc.perform(get("/api/v1/feedback/" + feedbackId).header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk());
		mockMvc.perform(patch("/api/v1/feedback/" + feedbackId)
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"status\":\"UNDER_REVIEW\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status").value("UNDER_REVIEW"));
		mockMvc.perform(post("/api/v1/feedback/" + feedbackId + "/triage").header("Authorization", "Bearer " + developer))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.data.id").exists())
				.andExpect(jsonPath("$.data.status").value("PENDING"));
		mockMvc.perform(get("/api/v1/feedback/" + feedbackId + "/triage").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status").value("COMPLETED"));
		mockMvc.perform(get("/api/v1/feedback/" + feedbackId + "/analysis").header("Authorization", "Bearer " + customer))
				.andExpect(status().isForbidden());
		mockMvc.perform(get("/api/v1/feedback/" + feedbackId + "/analysis").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.suggestedPriority").value("HIGH"))
				.andExpect(jsonPath("$.data.summary").value("The export action does not run."))
				.andExpect(jsonPath("$.data.clarificationQuestions[0]").value("Which browser shows the failure?"));
		mockMvc.perform(post("/api/v1/feedback/" + feedbackId + "/clarifications")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"questions\":[\"Which browser?\"]}"))
				.andExpect(status().isCreated());

		String planId = id(mockMvc.perform(post("/api/v1/feedback/" + feedbackId + "/plans")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"summary\":\"Fix the export handler\",\"technicalSteps\":\"Update the button\",\"testingStrategy\":\"Click export\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"))
				.andExpect(jsonPath("$.data.jobId").exists())
				.andReturn());
		mockMvc.perform(post("/api/v1/plans/" + planId + "/executions")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"repositoryId\":\"" + UUID.randomUUID() + "\"}"))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("PLAN_NOT_APPROVED"));

		String repositoryId = id(mockMvc.perform(post("/api/v1/projects/" + projectId + "/repositories")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"owner\":\"acme\",\"repositoryName\":\"billing\",\"defaultBranch\":\"main\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.connectionStatus").value("CONNECTED"))
				.andReturn());
		mockMvc.perform(post("/api/v1/plans/" + planId + "/approve").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status").value("APPROVED"));
		String executionId = id(mockMvc.perform(post("/api/v1/plans/" + planId + "/executions")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"repositoryId\":\"" + repositoryId + "\"}"))
				.andExpect(status().isAccepted())
				.andExpect(jsonPath("$.data.status").value("PENDING"))
				.andExpect(jsonPath("$.data.jobId").exists())
				.andReturn());
		mockMvc.perform(get("/api/v1/executions/" + executionId + "/logs").header("Authorization", "Bearer " + customer))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));
		mockMvc.perform(put("/api/v1/executions/" + executionId + "/files/content")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"path\":\"src/export.ts\",\"content\":\"export const ready = true;\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.developerEdited").value(true));
		org.assertj.core.api.Assertions.assertThatThrownBy(
				() -> editor.writeFromAgent(UUID.fromString(executionId), "src/export.ts", "overwrite", false))
				.hasMessageContaining("explicit approval");
		editor.writeFromAgent(UUID.fromString(executionId), "src/export.ts", "approved overwrite", true);

		mockMvc.perform(get("/api/v1/projects/" + projectId + "/pull-requests").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/pull-requests/" + UUID.randomUUID() + "/merge").header("Authorization", "Bearer " + developer))
				.andExpect(status().isNotFound());

		long before = deployments.count();
		String delivery = "delivery-" + UUID.randomUUID();
		String payload = "{\"id\":\"dep-" + UUID.randomUUID() + "\",\"projectId\":\"" + projectId + "\",\"repositoryId\":\""
				+ repositoryId + "\",\"commitSha\":\"abc123\",\"environment\":\"production\",\"status\":\"DEPLOYED\",\"provider\":\"github-actions\"}";
		mockMvc.perform(post("/api/v1/webhooks/deployments")
				.header("X-Deployment-Signature-256", "sha256=deadbeef")
				.header("X-Coderobo-Delivery", delivery)
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("INVALID_WEBHOOK_SIGNATURE"));
		mockMvc.perform(post("/api/v1/webhooks/deployments")
				.header("X-Deployment-Signature-256", sign(payload))
				.header("X-Coderobo-Delivery", delivery)
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.duplicate").value(false))
				.andExpect(jsonPath("$.data.status").value("DEPLOYED"));
		mockMvc.perform(post("/api/v1/webhooks/deployments")
				.header("X-Deployment-Signature-256", sign(payload))
				.header("X-Coderobo-Delivery", delivery)
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.duplicate").value(true));
		assertThat(deployments.count()).isEqualTo(before + 1);

		mockMvc.perform(get("/api/v1/projects/" + projectId + "/deployments").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(1));
		mockMvc.perform(post("/api/v1/projects/" + projectId + "/access-requests")
				.header("Authorization", "Bearer " + outsider)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"message\":\"Please add me\"}"))
				.andExpect(status().isCreated());
		String requestId = id(mockMvc.perform(get("/api/v1/projects/" + projectId + "/access-requests")
				.header("Authorization", "Bearer " + owner))
				.andExpect(status().isOk())
				.andReturn(), "$.data[0].id");
		mockMvc.perform(post("/api/v1/access-requests/" + requestId + "/reject").header("Authorization", "Bearer " + owner))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.status").value("REJECTED"));
	}

	private String invite(String ownerToken, String projectId, String email, String role) throws Exception {
		MvcResult result = mockMvc.perform(post("/api/v1/projects/" + projectId + "/invitations")
				.header("Authorization", "Bearer " + ownerToken)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"role\":\"" + role + "\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		return JsonPath.read(result.getResponse().getContentAsString(), "$.data.token");
	}

	private static String id(MvcResult result) throws Exception {
		return id(result, "$.data.id");
	}

	private static String id(MvcResult result, String path) throws Exception {
		return JsonPath.read(result.getResponse().getContentAsString(), path);
	}

	private String subjectOf(String token) {
		return tokens.verify(token).subject();
	}

	private static String sign(String payload) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(DEPLOYMENT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		return "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
	}

}
