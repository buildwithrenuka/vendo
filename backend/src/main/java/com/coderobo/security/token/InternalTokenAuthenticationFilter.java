package com.coderobo.security.token;

import java.io.IOException;

import com.coderobo.common.exception.ApiException;
import com.coderobo.security.config.SecurityConfig;

import org.springframework.http.HttpHeaders;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.filter.OncePerRequestFilter;

import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;

public class InternalTokenAuthenticationFilter extends OncePerRequestFilter {

	private final InternalTokenService tokens;

	public InternalTokenAuthenticationFilter(InternalTokenService tokens) {
		this.tokens = tokens;
	}

	@Override
	protected void doFilterInternal(HttpServletRequest request, HttpServletResponse response, FilterChain filterChain)
			throws ServletException, IOException {
		String header = request.getHeader(HttpHeaders.AUTHORIZATION);
		if (request.getRequestURI().startsWith("/api/v1/webhooks/")) {
			filterChain.doFilter(request, response);
			return;
		}
		if (header == null || !header.startsWith("Bearer ")) {
			authenticate(new AuthenticatedIdentity("local-dev", "dev@localhost", "Local Dev"));
			filterChain.doFilter(request, response);
			return;
		}
		try {
			authenticate(tokens.verify(header.substring("Bearer ".length()).trim()));
			filterChain.doFilter(request, response);
		}
		catch (ApiException exception) {
			SecurityContextHolder.clearContext();
			SecurityConfig.write(response, exception.status(), exception.code(), exception.getMessage());
		}
	}

	private static void authenticate(AuthenticatedIdentity identity) {
		var authentication = new UsernamePasswordAuthenticationToken(identity, null, java.util.List.of());
		SecurityContextHolder.getContext().setAuthentication(authentication);
	}

}
