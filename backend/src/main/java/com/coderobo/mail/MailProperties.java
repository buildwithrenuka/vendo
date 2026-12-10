package com.coderobo.mail;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coderobo.mail")
public class MailProperties {

	private String resendApiKey = "";

	private String from = "CodeRobo <onboarding@resend.dev>";

	private String appBaseUrl = "http://localhost:3000";

	public String getResendApiKey() {
		return resendApiKey;
	}

	public void setResendApiKey(String resendApiKey) {
		this.resendApiKey = resendApiKey == null ? "" : resendApiKey;
	}

	public boolean hasApiKey() {
		return !resendApiKey.isBlank();
	}

	public String getFrom() {
		return from == null || from.isBlank() ? "CodeRobo <onboarding@resend.dev>" : from;
	}

	public void setFrom(String from) {
		this.from = from;
	}

	public String getAppBaseUrl() {
		String base = appBaseUrl == null || appBaseUrl.isBlank() ? "http://localhost:3000" : appBaseUrl.trim();
		return base.endsWith("/") ? base.substring(0, base.length() - 1) : base;
	}

	public void setAppBaseUrl(String appBaseUrl) {
		this.appBaseUrl = appBaseUrl;
	}

	@Override
	public String toString() {
		return "MailProperties[resendApiKey=" + (hasApiKey() ? "set" : "missing") + ", from=" + getFrom() + "]";
	}
}
