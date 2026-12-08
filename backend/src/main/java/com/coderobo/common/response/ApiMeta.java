package com.coderobo.common.response;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ApiMeta(
		String requestId,
		Integer page,
		Integer size,
		Long totalElements,
		Integer totalPages) {

	public ApiMeta(String requestId) {
		this(requestId, null, null, null, null);
	}

}
