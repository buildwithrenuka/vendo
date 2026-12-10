package com.coderobo.integration.github.app;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import com.coderobo.audit.service.AuditService;
import com.coderobo.common.exception.ApiException;
import com.coderobo.integration.github.app.GithubAppClient.Installation;
import com.coderobo.integration.github.app.GithubAppClient.Repo;
import com.coderobo.integration.github.app.GithubAppDtos.AvailableRepository;
import com.coderobo.integration.github.app.GithubAppDtos.CompleteRequest;
import com.coderobo.integration.github.app.GithubAppDtos.InstallUrl;
import com.coderobo.integration.github.app.GithubAppDtos.InstallationResponse;
import com.coderobo.integration.github.app.GithubAppDtos.RepositoryStatus;
import com.coderobo.account.membership.service.MembershipService;
import com.coderobo.account.project.entity.Project;
import com.coderobo.account.project.service.ProjectService;
import com.coderobo.integration.repository.entity.RepositoryConnection;
import com.coderobo.integration.repository.persistence.RepositoryConnectionRepository;
import com.coderobo.account.user.entity.UserProfile;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class GithubInstallationService {

	/** What CodeRobo needs to read code, push a branch, and open a pull request. */
	static final Map<String, String> REQUIRED_PERMISSIONS = Map.of("metadata", "read", "contents", "write", "pull_requests",
			"write");

	private final GithubAppProperties properties;
	private final GithubAppClient github;
	private final GithubInstallState states;
	private final GithubInstallationRepository installations;
	private final RepositoryConnectionRepository connections;
	private final ProjectService projects;
	private final MembershipService memberships;
	private final AuditService audit;

	public GithubInstallationService(GithubAppProperties properties, GithubAppClient github, GithubInstallState states,
			GithubInstallationRepository installations, RepositoryConnectionRepository connections, ProjectService projects,
			MembershipService memberships, AuditService audit) {
		this.properties = properties;
		this.github = github;
		this.states = states;
		this.installations = installations;
		this.connections = connections;
		this.projects = projects;
		this.memberships = memberships;
		this.audit = audit;
	}

	public record Resolved(Repo repo, long installationId) {
	}

	@Transactional(readOnly = true)
	public InstallUrl installUrl(UUID projectId) {
		Project project = projects.requireExisting(projectId);
		UserProfile user = requireInstaller(project);
		requireConfigured();
		String state = states.issue(projectId, user.getId());
		return new InstallUrl("https://github.com/apps/" + properties.getSlug() + "/installations/new?state=" + state);
	}

	@Transactional
	public InstallationResponse complete(CompleteRequest request) {
		UserProfile user = memberships.ensureCurrentProfile();
		GithubInstallState.Payload payload = states.verify(request.state())
				.filter(value -> value.userId().equals(user.getId()))
				.orElseThrow(() -> new ApiException(HttpStatus.BAD_REQUEST, "INVALID_INSTALL_STATE",
						"This install link is invalid or has expired. Start the install again from the project page."));
		Project project = projects.requireExisting(payload.projectId());
		requireInstaller(project);
		requireConfigured();
		Installation remote = github.getInstallation(request.installationId());
		GithubInstallation installation = installations
				.findByProjectIdAndInstallationId(project.getId(), remote.id())
				.orElseGet(() -> GithubInstallation.create(project.getId(), remote.id(), remote.accountLogin(),
						remote.accountType(), user.getId()));
		installation.refresh(remote.accountLogin(), remote.accountType());
		GithubInstallation saved = installations.save(installation);
		audit.record(user.getId(), project.getWorkspaceId(), project.getId(), "GITHUB_APP_INSTALLED", "GITHUB_INSTALLATION",
				saved.getId(), "SUCCESS", null);
		return toResponse(saved, remote.permissions());
	}

	@Transactional(readOnly = true)
	public List<InstallationResponse> list(UUID projectId) {
		projects.requireExisting(projectId);
		memberships.requireProjectStaff(projectId);
		return installations.findByProjectIdOrderByCreatedAtAsc(projectId).stream().map(installation -> {
			Map<String, String> permissions = null;
			try {
				permissions = github.getInstallation(installation.getInstallationId()).permissions();
			}
			catch (ApiException exception) {
				// Show the stored installation even when GitHub cannot be reached right now.
			}
			return toResponse(installation, permissions);
		}).toList();
	}

	@Transactional(readOnly = true)
	public List<AvailableRepository> availableRepositories(UUID projectId) {
		projects.requireExisting(projectId);
		memberships.requireProjectStaff(projectId);
		List<AvailableRepository> result = new ArrayList<>();
		for (GithubInstallation installation : installations.findByProjectIdOrderByCreatedAtAsc(projectId)) {
			for (Repo repo : github.listRepositories(installation.getInstallationId())) {
				result.add(new AvailableRepository(repo.id(), repo.owner(), repo.name(), repo.defaultBranch(), repo.isPrivate(),
						installation.getInstallationId()));
			}
		}
		return result;
	}

	@Transactional(readOnly = true)
	public boolean hasInstallations(UUID projectId) {
		return !installations.findByProjectIdOrderByCreatedAtAsc(projectId).isEmpty();
	}

	/** Finds the repository through the project's installations, or fails when none of them can reach it. */
	@Transactional(readOnly = true)
	public Resolved requireAccessible(UUID projectId, String owner, String name) {
		for (GithubInstallation installation : installations.findByProjectIdOrderByCreatedAtAsc(projectId)) {
			Optional<Repo> repo = github.findRepository(installation.getInstallationId(), owner, name);
			if (repo.isPresent()) {
				return new Resolved(repo.get(), installation.getInstallationId());
			}
		}
		throw new ApiException(HttpStatus.UNPROCESSABLE_ENTITY, "REPOSITORY_NOT_ACCESSIBLE",
				"The CodeRobo GitHub App cannot access " + owner + "/" + name
						+ ". Install the app on that repository, then try again.");
	}

	@Transactional(readOnly = true)
	public RepositoryStatus status(UUID repositoryId) {
		RepositoryConnection connection = connections.findById(repositoryId)
				.orElseThrow(() -> new ApiException(HttpStatus.NOT_FOUND, "REPOSITORY_NOT_FOUND", "Repository not found."));
		memberships.requireProjectStaff(connection.getProjectId());
		Long installationId = parse(connection.getInstallationReference());
		if (installationId == null) {
			return new RepositoryStatus(false, connection.getDefaultBranch(), null, Map.of(), missing(Map.of()));
		}
		Installation installation = github.getInstallation(installationId);
		Optional<Repo> repo = github.findRepository(installationId, connection.getOwner(), connection.getRepositoryName());
		return new RepositoryStatus(repo.isPresent(), repo.map(Repo::defaultBranch).orElse(connection.getDefaultBranch()),
				installationId, installation.permissions(), missing(installation.permissions()));
	}

	private UserProfile requireInstaller(Project project) {
		try {
			memberships.requireWorkspaceManager(project.getWorkspaceId());
		}
		catch (ApiException exception) {
			memberships.requireProjectAdmin(project.getId());
		}
		return memberships.currentProfile();
	}

	private void requireConfigured() {
		if (!properties.isConfigured()) {
			throw new ApiException(HttpStatus.CONFLICT, "GITHUB_APP_NOT_CONFIGURED",
					"The GitHub App is not configured on this server.");
		}
	}

	private InstallationResponse toResponse(GithubInstallation installation, Map<String, String> permissions) {
		return new InstallationResponse(installation.getId(), installation.getProjectId(), installation.getInstallationId(),
				installation.getAccountLogin(), installation.getAccountType(), installation.getCreatedAt(), permissions,
				permissions == null ? null : missing(permissions));
	}

	private static List<String> missing(Map<String, String> granted) {
		return REQUIRED_PERMISSIONS.entrySet().stream()
				.filter(required -> !satisfies(granted.get(required.getKey()), required.getValue()))
				.map(required -> required.getKey() + ":" + required.getValue())
				.sorted()
				.toList();
	}

	private static boolean satisfies(String granted, String required) {
		if (granted == null) {
			return false;
		}
		return "write".equals(granted) || "admin".equals(granted) || granted.equals(required);
	}

	private static Long parse(String value) {
		try {
			return value == null ? null : Long.valueOf(value.trim());
		}
		catch (NumberFormatException exception) {
			return null;
		}
	}

}
