package com.coderobo.ai.model;

import org.springframework.context.annotation.Profile;
import org.springframework.stereotype.Component;

@Component
@Profile("test")
public class StubOpenAiClient implements OpenAiClient {

	@Override
	public String completeJson(String systemPrompt, String userPrompt) {
		return """
				{"category":"BUG","summary":"The export action does not run.","suggestedPriority":"HIGH","duplicateCandidates":[],"missingInformation":["Browser name"],"clarificationQuestions":["Which browser shows the failure?"],"confidence":0.82}
				""";
	}

}
