package com.coderobo.integration.github.app;

import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface GithubAppClient {

	Installation getInstallation(long installationId);

	List<Repo> listRepositories(long installationId);

	Optional<Repo> findRepository(long installationId, String owner, String name);

	record Installation(long id, String accountLogin, String accountType, Map<String, String> permissions) {
	}

	record Repo(long id, String owner, String name, String defaultBranch, boolean isPrivate) {
	}

}
