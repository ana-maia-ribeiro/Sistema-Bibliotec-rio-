package com.bibliotecario.backend.modal.dto;

import java.time.LocalTime;

import com.bibliotecario.backend.modal.entites.Role;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public record LibrarianRequest(
		@NotBlank String name,
		@NotBlank @Email String email,
		@NotNull LocalTime entrance,
		@NotNull LocalTime exit,
		@Pattern(regexp = PasswordRules.REGEX, message = PasswordRules.MESSAGE) String password,
		Role role) {
}
