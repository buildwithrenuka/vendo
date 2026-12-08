package com.coderobo.security.token;

import com.coderobo.common.exception.ApiException;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;

public final class CurrentIdentity {

	private CurrentIdentity() {
	}

	public static AuthenticatedIdentity get() {
		Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
		if (authentication == null || !(authentication.getPrincipal() instanceof AuthenticatedIdentity identity)) {
			throw new ApiException(HttpStatus.UNAUTHORIZED, "UNAUTHENTICATED", "Authentication is required.");
		}
		return identity;
	}

}
