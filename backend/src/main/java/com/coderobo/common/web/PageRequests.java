package com.coderobo.common.web;

import com.coderobo.common.exception.ApiException;

import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;

public final class PageRequests {

	public static final int MAX_PAGE_SIZE = 100;

	private PageRequests() {
	}

	public static Pageable of(int page, int size, Sort sort) {
		if (page < 0) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR", "page: must be zero or greater.");
		}
		if (size < 1 || size > MAX_PAGE_SIZE) {
			throw new ApiException(HttpStatus.BAD_REQUEST, "VALIDATION_ERROR",
					"size: must be between 1 and " + MAX_PAGE_SIZE + ".");
		}
		return PageRequest.of(page, size, sort);
	}

}
