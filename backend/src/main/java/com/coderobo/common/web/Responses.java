package com.coderobo.common.web;

import com.coderobo.common.response.ApiResponse;

import org.springframework.data.domain.Page;

import jakarta.servlet.http.HttpServletRequest;

public final class Responses {

	private Responses() {
	}

	public static <T> ApiResponse<T> ok(T data, HttpServletRequest request) {
		return ApiResponse.of(data, RequestIds.from(request));
	}

	public static <T> ApiResponse<T> page(Page<?> source, T data, HttpServletRequest request) {
		return ApiResponse.page(data, RequestIds.from(request), source.getNumber(), source.getSize(),
				source.getTotalElements(), source.getTotalPages());
	}

}
