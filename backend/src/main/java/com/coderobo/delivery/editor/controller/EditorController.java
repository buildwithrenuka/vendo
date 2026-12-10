package com.coderobo.delivery.editor.controller;

import java.util.List;
import java.util.UUID;

import com.coderobo.common.response.ApiResponse;
import com.coderobo.common.web.Responses;
import com.coderobo.delivery.editor.dto.EditorDtos.Content;
import com.coderobo.delivery.editor.dto.EditorDtos.Diff;
import com.coderobo.delivery.editor.dto.EditorDtos.Entry;
import com.coderobo.delivery.editor.dto.EditorDtos.SaveRequest;
import com.coderobo.delivery.editor.service.EditorService;

import org.springframework.data.domain.Page;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;

@RestController
@RequestMapping("/api/v1/executions/{id}")
public class EditorController {

	private final EditorService editor;

	public EditorController(EditorService editor) {
		this.editor = editor;
	}

	@GetMapping("/files")
	public ApiResponse<List<Entry>> files(@PathVariable UUID id, @RequestParam(defaultValue = "0") int page,
			@RequestParam(defaultValue = "20") int size, HttpServletRequest httpRequest) {
		Page<Entry> result = editor.list(id, page, size);
		return Responses.page(result, result.getContent(), httpRequest);
	}

	@GetMapping("/files/content")
	public ApiResponse<Content> content(@PathVariable UUID id, @RequestParam String path, HttpServletRequest httpRequest) {
		return Responses.ok(editor.content(id, path), httpRequest);
	}

	@PutMapping("/files/content")
	public ApiResponse<Content> save(@PathVariable UUID id, @Valid @RequestBody SaveRequest request, HttpServletRequest httpRequest) {
		return Responses.ok(editor.save(id, request), httpRequest);
	}

	@GetMapping("/diff")
	public ApiResponse<List<Diff>> diff(@PathVariable UUID id, @RequestParam(required = false) String path,
			HttpServletRequest httpRequest) {
		return Responses.ok(editor.diff(id, path), httpRequest);
	}

}
