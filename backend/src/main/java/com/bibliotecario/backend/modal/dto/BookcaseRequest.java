package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BookcaseRequest(
		@NotBlank String hallway,
		@NotBlank String shelf,
		@NotNull Integer number) {
}
