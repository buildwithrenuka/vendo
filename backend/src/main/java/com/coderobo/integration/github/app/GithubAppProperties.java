package com.coderobo.integration.github.app;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coderobo.github-app")
public class GithubAppProperties {

	private String appId = "";

	private String slug = "";

	private String privateKey = "";

	public String getAppId() {
		return appId;
	}

	public void setAppId(String appId) {
		this.appId = appId == null ? "" : appId.trim();
	}

	public String getSlug() {
		return slug;
	}

	public void setSlug(String slug) {
		this.slug = slug == null ? "" : slug.trim();
	}

	/** The PEM text. Literal "\n" sequences are accepted so the key can sit on one line in an env file. */
	public String getPrivateKey() {
		return privateKey.replace("\\n", "\n");
	}

	public void setPrivateKey(String privateKey) {
		this.privateKey = privateKey == null ? "" : privateKey;
	}

	public boolean isConfigured() {
		return !appId.isBlank() && !slug.isBlank() && !privateKey.isBlank();
	}

	@Override
	public String toString() {
		return "GithubAppProperties[configured=" + isConfigured() + ", slug=" + slug + "]";
	}
}
