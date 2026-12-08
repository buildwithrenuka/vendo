package com.coderobo.workspace;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.util.UUID;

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

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class WorkspaceListApiTest {

	@Autowired
	private MockMvc mockMvc;

	@Autowired
	private InternalTokenService tokens;

	@Autowired
	private UserProfileRepository profiles;

	@Autowired
	private WorkspaceMemberRepository members;

	@Test
	void listsOnlyActiveWorkspacesForTheCaller() throws Exception {
		String ownerSubject = "auth-" + UUID.randomUUID();
		String owner = tokens.issue(ownerSubject, "owner@example.com", "Owner");
		String other = tokens.issue("auth-" + UUID.randomUUID(), "other@example.com", "Other");

		String firstId = create(owner, "First Lab", "first-" + UUID.randomUUID().toString().substring(0, 8));
		String secondId = create(owner, "Second Lab", "second-" + UUID.randomUUID().toString().substring(0, 8));
		String hiddenId = create(other, "Hidden Lab", "hidden-" + UUID.randomUUID().toString().substring(0, 8));

		UUID ownerId = profiles.findByBetterAuthUserId(ownerSubject).orElseThrow().getId();
		var revoked = members.findByWorkspaceIdAndUserId(UUID.fromString(firstId), ownerId).orElseThrow();
		revoked.revoke();
		members.save(revoked);

		mockMvc.perform(get("/api/v1/workspaces").header("Authorization", "Bearer " + owner))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(1))
				.andExpect(jsonPath("$.data[0].id").value(secondId))
				.andExpect(jsonPath("$.data[0].name").value("Second Lab"))
				.andExpect(jsonPath("$.meta.page").value(0))
				.andExpect(jsonPath("$.meta.size").value(20))
				.andExpect(jsonPath("$.meta.totalElements").value(1))
				.andExpect(jsonPath("$.meta.totalPages").value(1))
				.andExpect(jsonPath("$.meta.requestId").exists())
				.andExpect(jsonPath("$.data[?(@.id == '" + hiddenId + "')]").isEmpty())
				.andExpect(jsonPath("$.data[?(@.id == '" + firstId + "')]").isEmpty());
	}

	@Test
	void returnsAnEmptyPageWhenTheCallerHasNoWorkspaces() throws Exception {
		String token = tokens.issue("auth-" + UUID.randomUUID(), "empty@example.com", "Empty");

		mockMvc.perform(get("/api/v1/workspaces").header("Authorization", "Bearer " + token))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(0))
				.andExpect(jsonPath("$.meta.totalElements").value(0))
				.andExpect(jsonPath("$.meta.totalPages").value(0));
	}

	@Test
	void paginatesNewestMembershipFirst() throws Exception {
		String token = tokens.issue("auth-" + UUID.randomUUID(), "pages@example.com", "Pages");
		String older = create(token, "Older Lab", "older-" + UUID.randomUUID().toString().substring(0, 8));
		Thread.sleep(20);
		String newer = create(token, "Newer Lab", "newer-" + UUID.randomUUID().toString().substring(0, 8));

		mockMvc.perform(get("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.param("page", "0")
						.param("size", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data.length()").value(1))
				.andExpect(jsonPath("$.data[0].id").value(newer))
				.andExpect(jsonPath("$.meta.page").value(0))
				.andExpect(jsonPath("$.meta.size").value(1))
				.andExpect(jsonPath("$.meta.totalElements").value(2))
				.andExpect(jsonPath("$.meta.totalPages").value(2));

		mockMvc.perform(get("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.param("page", "1")
						.param("size", "1"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.data[0].id").value(older));
	}

	@Test
	void allowsACallWithoutATokenAndRejectsInvalidPageSize() throws Exception {
		mockMvc.perform(get("/api/v1/workspaces"))
				.andExpect(status().isOk());

		String token = tokens.issue("auth-" + UUID.randomUUID(), "badpage@example.com", "Bad Page");
		mockMvc.perform(get("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.param("page", "-1"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));

		mockMvc.perform(get("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.param("size", "101"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.code").value("VALIDATION_ERROR"));
	}

	private String create(String token, String name, String slug) throws Exception {
		String body = mockMvc.perform(post("/api/v1/workspaces")
						.header("Authorization", "Bearer " + token)
						.contentType(MediaType.APPLICATION_JSON)
						.content("{\"name\":\"" + name + "\",\"slug\":\"" + slug + "\"}"))
				.andExpect(status().isCreated())
				.andReturn()
				.getResponse()
				.getContentAsString();
		String id = com.jayway.jsonpath.JsonPath.read(body, "$.data.id");
		assertThat(id).isNotBlank();
		return id;
	}

}
