package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CourseRequest(
		@NotBlank String description,
		@NotBlank String classroom,
		@NotBlank String runner,
		@NotNull Integer nivel) {
}
