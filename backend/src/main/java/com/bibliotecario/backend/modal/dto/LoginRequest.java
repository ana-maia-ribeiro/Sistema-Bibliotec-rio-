package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequest(
		@NotBlank String login,
		@NotBlank String password) {
}
