package com.bibliotecario.backend.security;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import com.bibliotecario.backend.modal.entites.Role;

@Service
public class TokenService {

	public static final String ISSUER = "sistema-bibliotecario";

	@Autowired
	private JwtEncoder jwtEncoder;

	@Value("${app.jwt.expiration-minutes}")
	private long expirationMinutes;

	public String generate(String login, Long userId, String name, Role role, Integer tokenVersion) {
		Instant now = Instant.now();
		JwtClaimsSet claims = JwtClaimsSet.builder()
				.issuer(ISSUER)
				.issuedAt(now)
				.expiresAt(now.plus(expirationMinutes, ChronoUnit.MINUTES))
				.subject(login)
				.claim("uid", userId)
				.claim("name", name)
				.claim("role", role.name())
				.claim("ver", tokenVersion)
				.build();
		JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
		return jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();
	}

	public long getExpirationSeconds() {
		return expirationMinutes * 60;
	}
}
