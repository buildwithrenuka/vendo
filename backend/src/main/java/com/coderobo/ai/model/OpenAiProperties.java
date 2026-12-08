package com.coderobo.ai.model;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "coderobo.openai")
public class OpenAiProperties {

	private String apiKey = "";

	private String model = "gpt-4o-mini";

	public String getApiKey() {
		return apiKey;
	}

	public void setApiKey(String apiKey) {
		this.apiKey = apiKey == null ? "" : apiKey;
	}

	public boolean hasApiKey() {
		return !apiKey.isBlank();
	}

	public String getModel() {
		return model == null || model.isBlank() ? "gpt-4o-mini" : model;
	}

	public void setModel(String model) {
		this.model = model;
	}

	@Override
	public String toString() {
		return "OpenAiProperties[apiKey=" + (hasApiKey() ? "set" : "missing") + ", model=" + getModel() + "]";
	}
}
