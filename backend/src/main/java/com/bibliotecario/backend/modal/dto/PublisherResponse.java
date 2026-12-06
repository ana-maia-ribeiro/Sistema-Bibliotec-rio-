package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Publisher;

public record PublisherResponse(Long id, Integer code, String description) {

	public static PublisherResponse from(Publisher p) {
		return new PublisherResponse(p.getId(), p.getCode(), p.getDescription());
	}
}
