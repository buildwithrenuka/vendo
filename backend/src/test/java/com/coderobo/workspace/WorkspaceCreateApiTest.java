package com.coderobo.workspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

import com.coderobo.membership.entity.MembershipStatus;
import com.coderobo.membership.entity.WorkspaceRole;
import com.coderobo.membership.repository.WorkspaceMemberRepository;
import com.coderobo.security.token.InternalTokenService;
import com.coderobo.user.repository.UserProfileRepository;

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
class WorkspaceCreateApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InternalTokenService tokens;

	@Autowired
	private UserProfileRepository profiles;

	@Autowired
	private WorkspaceMemberRepository members;

	@Test
	void createsWorkspaceAndOwnerMembership() throws Exception {
		String subject = "auth-" + UUID.randomUUID();
		String token = tokens.issue(subject, "ada@example.com", "Ada Lovelace");

		MvcResult result = mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Ada Labs\",\"ownerUserId\":\"00000000-0000-0000-0000-000000000000\"}"))
				.andExpect(status().isCreated())
				.andExpect(header().exists("X-Request-Id"))
				.andExpect(jsonPath("$.data.name").value("Ada Labs"))
				.andExpect(jsonPath("$.data.slug").value("ada-labs"))
				.andExpect(jsonPath("$.data.ownerUserId").exists())
				.andExpect(jsonPath("$.meta.requestId").exists())
				.andReturn();

		String requestId = result.getResponse().getHeader("X-Request-Id");
		assertThat(result.getResponse().getContentAsString()).contains("\"requestId\":\"" + requestId + "\"");

		UUID ownerId = profiles.findByBetterAuthUserId(subject).orElseThrow().getId();
		assertThat(result.getResponse().getContentAsString()).contains(ownerId.toString());
		assertThat(result.getResponse().getContentAsString()).doesNotContain("00000000-0000-0000-0000-000000000000");

		UUID workspaceId = UUID.fromString(com.jayway.jsonpath.JsonPath.read(result.getResponse().getContentAsString(), "$.data.id"));
		var membership = members.findByWorkspaceIdAndUserId(workspaceId, ownerId).orElseThrow();
		assertThat(membership.getRole()).isEqualTo(WorkspaceRole.WORKSPACE_OWNER);
		assertThat(membership.getStatus()).isEqualTo(MembershipStatus.ACTIVE);
	}

	@Test
	void usesExplicitSlug() throws Exception {
		String token = tokens.issue("auth-" + UUID.randomUUID(), "grace@example.com", "Grace");

		mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Grace Hopper\",\"slug\":\"hopper-lab\"}"))
				.andExpect(status().isCreated())
				.andExpect(jsonPath("$.data.slug").value("hopper-lab"));
	}

	@Test
	void rejectsDuplicateSlug() throws Exception {
		String first = tokens.issue("auth-" + UUID.randomUUID(), "one@example.com", "One");
		String second = tokens.issue("auth-" + UUID.randomUUID(), "two@example.com", "Two");
		String body = "{\"name\":\"Shared\",\"slug\":\"shared-lab\"}";

		mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + first)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + second)
						.contentType(MediaType.APPLICATION_JSON)
						.content(body))
				.andExpect(status().isConflict())
				.andExpect(jsonPath("$.code").value("SLUG_ALREADY_EXISTS"));
	}

	@Test
	void allowsACallWithoutATokenAndRejectsInvalidTokenAndBlankName() throws Exception {
		mockMvc.perform(post("/api/v1/workspaces")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"No Auth\",\"slug\":\"no-auth-" + UUID.randomUUID().toString().substring(0, 8) + "\"}"))
				.andExpect(status().isCreated());

		mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer not-a-token")
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"Bad Token\"}"))
				.andExpect(status().isUnauthorized())
				.andExpect(jsonPath("$.code").value("UNAUTHENTICATED"));

		String token = tokens.issue("auth-" + UUID.randomUUID(), "blank@example.com", "Blank");
		mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"   \"}"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
	}

	@Test
	void healthRemainsPublic() throws Exception {
		mockMvc.perform(org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get("/api/health"))
				.andExpect(status().isOk());
	}

}
