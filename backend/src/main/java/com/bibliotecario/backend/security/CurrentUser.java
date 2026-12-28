package com.bibliotecario.backend.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Component;

import com.bibliotecario.backend.modal.entites.Role;

@Component
public class CurrentUser {

	public String login() {
		return jwt().getSubject();
	}

	public Long userId() {
		Object uid = jwt().getClaim("uid");
		return ((Number) uid).longValue();
	}

	public Role role() {
		return Role.valueOf(jwt().getClaimAsString("role"));
	}

	public String name() {
		return jwt().getClaimAsString("name");
	}

	public boolean isStudent() {
		return role() == Role.STUDENT;
	}

	private Jwt jwt() {
		Authentication auth = SecurityContextHolder.getContext().getAuthentication();
		if (auth == null || !(auth.getPrincipal() instanceof Jwt jwt)) {
			throw new IllegalStateException("Nenhum usuario autenticado nesta requisicao");
		}
		return jwt;
	}
}
