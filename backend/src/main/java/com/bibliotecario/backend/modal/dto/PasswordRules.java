package com.bibliotecario.backend.modal.dto;

public final class PasswordRules {

	public static final String REGEX = "^(?=.*\\p{L})(?=.*\\d)\\S{8,72}$";
	public static final String MESSAGE = "a senha deve ter de 8 a 72 caracteres, sem espacos, com pelo menos uma letra e um numero";

	private PasswordRules() {
	}
}
