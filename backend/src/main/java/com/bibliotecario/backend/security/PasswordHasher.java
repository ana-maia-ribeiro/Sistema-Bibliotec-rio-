package com.bibliotecario.backend.security;

import java.nio.charset.StandardCharsets;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import com.bibliotecario.backend.exceptions.BusinessException;

@Component
public class PasswordHasher {

	private static final int BCRYPT_MAX_BYTES = 72;

	@Autowired
	private PasswordEncoder passwordEncoder;

	private volatile String dummyHash;

	public String hash(String raw) {
		if (raw.getBytes(StandardCharsets.UTF_8).length > BCRYPT_MAX_BYTES) {
			throw new BusinessException("A senha e longa demais (letras acentuadas contam em dobro)");
		}
		return passwordEncoder.encode(raw);
	}

	public boolean matches(String raw, String hash) {
		if (hash == null) {
			passwordEncoder.matches(raw, dummyHash());
			return false;
		}
		return passwordEncoder.matches(raw, hash);
	}

	public void simulateCheck(String raw) {
		passwordEncoder.matches(raw, dummyHash());
	}

	private String dummyHash() {
		if (dummyHash == null) {
			dummyHash = passwordEncoder.encode("senha-ficticia-para-tempo-constante");
		}
		return dummyHash;
	}
}
