package com.bibliotecario.backend.security;

import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.InvalidBearerTokenException;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;

@Component
public class TokenUserConverter implements Converter<Jwt, AbstractAuthenticationToken> {

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Override
	public AbstractAuthenticationToken convert(Jwt jwt) {
		Role role = parseRole(jwt.getClaimAsString("role"));
		Long userId = number(jwt.getClaim("uid"));
		Long version = number(jwt.getClaim("ver"));
		if (role == null || userId == null || version == null || !isCurrent(role, userId, version.intValue())) {
			throw new InvalidBearerTokenException("Token revogado ou usuario sem acesso");
		}
		return new JwtAuthenticationToken(jwt, List.of(new SimpleGrantedAuthority("ROLE_" + role.name())),
				jwt.getSubject());
	}

	private boolean isCurrent(Role role, Long userId, int version) {
		if (role == Role.STUDENT) {
			return studentRepository.findById(userId)
					.map(s -> s.getPassword() != null && Objects.equals(s.getTokenVersion(), version))
					.orElse(false);
		}
		return librarianRepository.findById(userId)
				.map(l -> l.getPassword() != null && l.getRole() == role
						&& Objects.equals(l.getTokenVersion(), version))
				.orElse(false);
	}

	private static Role parseRole(String value) {
		try {
			return value == null ? null : Role.valueOf(value);
		} catch (IllegalArgumentException e) {
			return null;
		}
	}

	private static Long number(Object value) {
		return value instanceof Number n ? n.longValue() : null;
	}
}
