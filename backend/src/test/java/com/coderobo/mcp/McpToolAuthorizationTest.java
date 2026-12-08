package com.coderobo.mcp;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.UUID;

import javax.crypto.Mac;
import javax.crypto.spec.SecretKeySpec;

import com.coderobo.audit.repository.AuditLogRepository;
import com.coderobo.pullrequest.repository.PullRequestRepository;
import com.coderobo.security.token.InternalTokenService;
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
class McpToolAuthorizationTest {

	private static final String DEPLOYMENT_SECRET = "test-only-deployment-webhook-secret";

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InternalTokenService tokens;

	@Autowired
	private AuditLogRepository auditLogs;

	@Autowired
	private PullRequestRepository pullRequests;

	@Test
	void toolsCheckIdentityRolePlanApprovalAndDoNotMergeOrInventDeployments() throws Exception {
		String owner = tokens.issue("auth-" + UUID.randomUUID(), "owner-" + UUID.randomUUID() + "@example.com", "Owner");
		String workspaceId = id(mockMvc.perform(post("/api/v1/workspaces")
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"MCP Lab\",\"slug\":\"mcp-" + UUID.randomUUID().toString().substring(0, 8) + "\"}"))
				.andExpect(status().isCreated())
				.andReturn());
		String projectId = id(mockMvc.perform(post("/api/v1/workspaces/" + workspaceId + "/projects")
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"MCP\",\"description\":\"Tools\"}"))
				.andExpect(status().isCreated())
				.andReturn());

		String customerEmail = "customer-" + UUID.randomUUID() + "@example.com";
		String customer = tokens.issue("auth-" + UUID.randomUUID(), customerEmail, "Customer");
		accept(owner, projectId, customerEmail, "CUSTOMER", customer);
		String feedbackId = id(mockMvc.perform(post("/api/v1/projects/" + projectId + "/feedback")
				.header("Authorization", "Bearer " + customer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"title\":\"Export fails\",\"description\":\"The export button does nothing.\",\"type\":\"BUG\",\"priority\":\"HIGH\"}"))
				.andExpect(status().isCreated())
				.andReturn());

		String developerEmail = "dev-" + UUID.randomUUID() + "@example.com";
		String developer = tokens.issue("auth-" + UUID.randomUUID(), developerEmail, "Developer");
		accept(owner, projectId, developerEmail, "DEVELOPER", developer);

		mockMvc.perform(post("/api/v1/mcp").contentType(MediaType.APPLICATION_JSON)
				.content(call("get_feedback", "{\"feedbackId\":\"" + feedbackId + "\"}")))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + customer)
				.header("X-CodeRobo-Agent", "FEEDBACK_TRIAGE")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_feedback", "{\"feedbackId\":\"" + feedbackId + "\"}")))
				.andExpect(status().isForbidden())
				.andExpect(jsonPath("$.code").value("FORBIDDEN"));

		String outsider = tokens.issue("auth-" + UUID.randomUUID(), "outsider-" + UUID.randomUUID() + "@example.com", "Outsider");
		String otherWorkspace = id(mockMvc.perform(post("/api/v1/workspaces")
				.header("Authorization", "Bearer " + outsider)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Other\",\"slug\":\"other-" + UUID.randomUUID().toString().substring(0, 8) + "\"}"))
				.andExpect(status().isCreated())
				.andReturn());
		mockMvc.perform(post("/api/v1/workspaces/" + otherWorkspace + "/projects")
				.header("Authorization", "Bearer " + outsider)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"name\":\"Other project\",\"description\":\"Elsewhere\"}"))
				.andExpect(status().isCreated());
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + outsider)
				.header("X-CodeRobo-Agent", "FEEDBACK_TRIAGE")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_feedback", "{\"feedbackId\":\"" + feedbackId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(true))
				.andExpect(jsonPath("$.result.structuredContent.code").value("PROJECT_ACCESS_DENIED"));

		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "FEEDBACK_TRIAGE")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"jsonrpc\":\"2.0\",\"id\":2,\"method\":\"tools/list\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.tools[?(@.name == 'get_feedback')]").exists())
				.andExpect(jsonPath("$.result.tools[?(@.name == 'create_working_branch')]").isEmpty())
				.andExpect(jsonPath("$.result.tools[?(@.name == 'merge_pull_request')]").isEmpty());

		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "FEEDBACK_TRIAGE")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_feedback", "{\"feedbackId\":\"" + feedbackId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(false))
				.andExpect(jsonPath("$.result.structuredContent.id").value(feedbackId));
		assertThat(auditLogs.countByAction("MCP_GET_FEEDBACK")).isPositive();

		String planId = id(mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "IMPLEMENTATION_PLANNING")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("create_implementation_plan",
						"{\"feedbackId\":\"" + feedbackId + "\",\"summary\":\"Fix export\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(false))
				.andExpect(jsonPath("$.result.structuredContent.status").value("PENDING_APPROVAL"))
				.andReturn(), "$.result.structuredContent.id");
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "IMPLEMENTATION_PLANNING")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("update_plan_status", "{\"planId\":\"" + planId + "\",\"status\":\"APPROVED\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(true))
				.andExpect(jsonPath("$.result.structuredContent.code").value("PLAN_APPROVAL_REQUIRED"));
		mockMvc.perform(getPlan(developer, planId)).andExpect(status().isOk()).andExpect(jsonPath("$.data.status").value("PENDING_APPROVAL"));

		String repositoryId = id(mockMvc.perform(post("/api/v1/projects/" + projectId + "/repositories")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"owner\":\"acme\",\"repositoryName\":\"billing\",\"defaultBranch\":\"main\"}"))
				.andExpect(status().isCreated())
				.andReturn());
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("create_working_branch",
						"{\"planId\":\"" + planId + "\",\"repositoryId\":\"" + repositoryId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(true))
				.andExpect(jsonPath("$.result.structuredContent.code").value("PLAN_NOT_APPROVED"));

		mockMvc.perform(post("/api/v1/plans/" + planId + "/approve").header("Authorization", "Bearer " + developer))
				.andExpect(status().isOk());
		String executionId = id(mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("create_working_branch",
						"{\"planId\":\"" + planId + "\",\"repositoryId\":\"" + repositoryId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(false))
				.andExpect(jsonPath("$.result.structuredContent.branchName").isNotEmpty())
				.andReturn(), "$.result.structuredContent.id");

		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("modify_file",
						"{\"executionId\":\"" + executionId + "\",\"path\":\"src/export.ts\",\"content\":\"export const ready = true;\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(false))
				.andExpect(jsonPath("$.result.structuredContent.developerEdited").value(false));
		mockMvc.perform(put("/api/v1/executions/" + executionId + "/files/content")
				.header("Authorization", "Bearer " + developer)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"path\":\"src/export.ts\",\"content\":\"export const ready = false;\"}"))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("modify_file",
						"{\"executionId\":\"" + executionId + "\",\"path\":\"src/export.ts\",\"content\":\"overwrite\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(true))
				.andExpect(jsonPath("$.result.structuredContent.code").value("DEVELOPER_EDIT_PROTECTED"));
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("run_tests", "{\"executionId\":\"" + executionId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.structuredContent.executed").value(false))
				.andExpect(jsonPath("$.result.structuredContent.status").value("NOT_RUN"));

		long pullRequestCount = pullRequests.count();
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("create_pull_request", "{\"executionId\":\"" + executionId + "\",\"title\":\"Fix export\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(true))
				.andExpect(jsonPath("$.result.structuredContent.code").value("GITHUB_APP_NOT_CONFIGURED"));
		assertThat(pullRequests.count()).isEqualTo(pullRequestCount);
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"jsonrpc\":\"2.0\",\"id\":9,\"method\":\"tools/list\"}"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.tools[?(@.name == 'merge_pull_request')]").isEmpty())
				.andExpect(jsonPath("$.result.tools[?(@.name == 'get_deployment_status')]").isEmpty());
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_IMPLEMENTATION")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_deployment_status", "{\"projectId\":\"" + projectId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.structuredContent.code").value("TOOL_NOT_PERMITTED"));

		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_REVIEW")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_deployment_status", "{\"projectId\":\"" + projectId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.structuredContent.status").value("NONE"));
		String payload = "{\"id\":\"dep-" + UUID.randomUUID() + "\",\"projectId\":\"" + projectId + "\",\"repositoryId\":\""
				+ repositoryId + "\",\"commitSha\":\"abc123\",\"environment\":\"production\",\"status\":\"DEPLOYED\",\"provider\":\"github-actions\"}";
		mockMvc.perform(post("/api/v1/webhooks/deployments")
				.header("X-Deployment-Signature-256", sign(payload))
				.header("X-Coderobo-Delivery", "delivery-" + UUID.randomUUID())
				.contentType(MediaType.APPLICATION_JSON)
				.content(payload))
				.andExpect(status().isOk());
		mockMvc.perform(post("/api/v1/mcp")
				.header("Authorization", "Bearer " + developer)
				.header("X-CodeRobo-Agent", "CODE_REVIEW")
				.contentType(MediaType.APPLICATION_JSON)
				.content(call("get_deployment_status", "{\"projectId\":\"" + projectId + "\"}")))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.result.isError").value(false))
				.andExpect(jsonPath("$.result.structuredContent.status").value("DEPLOYED"));
	}

	private org.springframework.test.web.servlet.RequestBuilder getPlan(String developer, String planId) {
		return org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/v1/plans/" + planId)
				.header("Authorization", "Bearer " + developer);
	}

	private void accept(String owner, String projectId, String email, String role, String token) throws Exception {
		MvcResult invite = mockMvc.perform(post("/api/v1/projects/" + projectId + "/invitations")
				.header("Authorization", "Bearer " + owner)
				.contentType(MediaType.APPLICATION_JSON)
				.content("{\"email\":\"" + email + "\",\"role\":\"" + role + "\"}"))
				.andExpect(status().isCreated())
				.andReturn();
		String inviteToken = JsonPath.read(invite.getResponse().getContentAsString(), "$.data.token");
		mockMvc.perform(post("/api/v1/invitations/" + inviteToken + "/accept").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk());
	}

	private static String call(String tool, String arguments) {
		return "{\"jsonrpc\":\"2.0\",\"id\":1,\"method\":\"tools/call\",\"params\":{\"name\":\"" + tool + "\",\"arguments\":"
				+ arguments + "}}";
	}

	private static String id(MvcResult result) throws Exception {
		return id(result, "$.data.id");
	}

	private static String id(MvcResult result, String path) throws Exception {
		return JsonPath.read(result.getResponse().getContentAsString(), path);
	}

	private static String sign(String payload) throws Exception {
		Mac mac = Mac.getInstance("HmacSHA256");
		mac.init(new SecretKeySpec(DEPLOYMENT_SECRET.getBytes(StandardCharsets.UTF_8), "HmacSHA256"));
		return "sha256=" + HexFormat.of().formatHex(mac.doFinal(payload.getBytes(StandardCharsets.UTF_8)));
	}

}
