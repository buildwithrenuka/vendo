package com.coderobo.ai.model;

public interface OpenAiClient {

	String completeJson(String systemPrompt, String userPrompt);

}
