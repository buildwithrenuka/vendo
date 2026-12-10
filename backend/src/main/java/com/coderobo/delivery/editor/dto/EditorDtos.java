package com.coderobo.delivery.editor.dto;

import java.time.Instant;

import com.coderobo.delivery.editor.entity.ExecutionFile;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public final class EditorDtos {

	private EditorDtos() {
	}

	public record SaveRequest(@NotBlank @Size(max = 512) String path, @NotNull @Size(max = 100000) String content) {
	}

	public record Entry(String path, boolean developerEdited, Instant updatedAt) {

		public static Entry from(ExecutionFile file) {
			return new Entry(file.getPath(), file.isDeveloperEdited(), file.getUpdatedAt());
		}
	}

	public record Content(String path, String content, boolean developerEdited, Instant updatedAt) {

		public static Content from(ExecutionFile file) {
			return new Content(file.getPath(), file.getContent(), file.isDeveloperEdited(), file.getUpdatedAt());
		}
	}

	public record Diff(String path, String diff, boolean developerEdited) {
	}

}
