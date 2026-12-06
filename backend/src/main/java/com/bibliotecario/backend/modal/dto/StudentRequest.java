package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StudentRequest(
		@NotBlank String name,
		@Email String email,
		@NotNull @Positive Integer semester,
		@NotNull Long courseId) {
}
