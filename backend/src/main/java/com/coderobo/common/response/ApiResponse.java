package com.coderobo.common.response;

public record ApiResponse<T>(T data, ApiMeta meta) {

	public static <T> ApiResponse<T> of(T data, String requestId) {
		return new ApiResponse<>(data, new ApiMeta(requestId));
	}

	public static <T> ApiResponse<T> page(T data, String requestId, int page, int size, long totalElements, int totalPages) {
		return new ApiResponse<>(data, new ApiMeta(requestId, page, size, totalElements, totalPages));
	}

}
