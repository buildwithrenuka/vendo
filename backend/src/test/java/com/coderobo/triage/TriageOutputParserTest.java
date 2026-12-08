package com.coderobo.triage;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import java.util.Set;
import java.util.UUID;

import tools.jackson.databind.ObjectMapper;

import org.junit.jupiter.api.Test;

class TriageOutputParserTest {

	private final TriageOutputParser parser = new TriageOutputParser(new ObjectMapper());

	@Test
	void keepsOnlyKnownDuplicateIds() {
		UUID known = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
		String json = """
				{"category":"BUG","summary":"Export is broken.","suggestedPriority":"high","duplicateCandidates":["%s","not-a-uuid","bbbbbbbb-bbbb-bbbb-bbbb-bbbbbbbbbbbb"],"missingInformation":["Browser"],"clarificationQuestions":["Which browser?"],"confidence":0.5}
				""".formatted(known);

		TriageOutput output = parser.parse(json, Set.of(known));

		assertThat(output.suggestedPriority()).isEqualTo("HIGH");
		assertThat(output.duplicateCandidates()).contains(known.toString()).doesNotContain("bbbbbbbb");
		assertThat(output.confidence()).isEqualTo(0.5);
	}

	@Test
	void rejectsAPriorityOutsideTheEnum() {
		assertThatThrownBy(() -> parser.parse("""
				{"category":"BUG","summary":"Export is broken.","suggestedPriority":"URGENT","duplicateCandidates":[],"missingInformation":[],"clarificationQuestions":[],"confidence":0.4}
				""", Set.of())).isInstanceOf(IllegalArgumentException.class);
	}

}
