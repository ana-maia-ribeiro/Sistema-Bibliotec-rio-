package com.bibliotecario.backend.modal.dto;

import java.time.LocalTime;

import com.bibliotecario.backend.modal.entites.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record LibrarianRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotNull LocalTime entrance,
		@NotNull LocalTime exit,
		@Size(min = 6, max = 72, message = "a senha deve ter entre 6 e 72 caracteres") String password,
		Role role) {
}
