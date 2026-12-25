package com.bibliotecario.backend.exceptions;

public class NotFoundException extends RuntimeException {

	private static final long serialVersionUID = 1L;

	public NotFoundException(String message) {
		super(message);
	}

	public NotFoundException(String entity, Object id) {
		this(entity + " " + id + " nao encontrado(a)");
	}
}
