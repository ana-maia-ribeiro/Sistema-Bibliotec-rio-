package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PublisherRequest(
		@NotNull Integer code,
		@NotBlank String description) {
}
