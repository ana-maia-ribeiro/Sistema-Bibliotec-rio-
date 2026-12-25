package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Role;

public record LoginResponse(
		String token,
		String type,
		long expiresIn,
		Role role,
		String name) {
}
