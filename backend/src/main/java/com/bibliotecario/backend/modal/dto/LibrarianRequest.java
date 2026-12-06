package com.bibliotecario.backend.modal.dto;

import java.time.LocalTime;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LibrarianRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotNull LocalTime entrance,
		@NotNull LocalTime exit) {
}
