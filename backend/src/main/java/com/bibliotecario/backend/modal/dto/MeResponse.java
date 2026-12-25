package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Role;

public record MeResponse(
		String login,
		String name,
		Role role) {
}
