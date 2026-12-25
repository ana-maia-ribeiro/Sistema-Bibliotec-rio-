package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

public record StudentRequest(
		@NotBlank String name,
		@Email String email,
		@NotNull @Positive Integer semester,
		@NotNull Long courseId,
		@Size(min = 6, max = 72, message = "a senha deve ter entre 6 e 72 caracteres") String password) {
}
