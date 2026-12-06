package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.TypeBook;

public record TypeBookResponse(Long id, Integer code, String description) {

	public static TypeBookResponse from(TypeBook t) {
		return new TypeBookResponse(t.getId(), t.getCode(), t.getDescription());
	}
}
