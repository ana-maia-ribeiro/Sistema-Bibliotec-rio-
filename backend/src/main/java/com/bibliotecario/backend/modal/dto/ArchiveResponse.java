package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Archive;

public record ArchiveResponse(
		Long id,
		String title,
		String subtitle,
		String author,
		Integer year,
		Integer edition,
		Integer volume,
		String location,
		Integer quantity,
		BookcaseResponse bookcase,
		PublisherResponse publisher,
		TypeBookResponse typebook) {

	public static ArchiveResponse from(Archive a) {
		return new ArchiveResponse(
				a.getId(),
				a.getTitle(),
				a.getSubtitle(),
				a.getAuthor(),
				a.getYear(),
				a.getEdition(),
				a.getVolume(),
				a.getLocation(),
				a.getQuantity(),
				BookcaseResponse.from(a.getBookcase()),
				PublisherResponse.from(a.getPublisher()),
				TypeBookResponse.from(a.getTypebook()));
	}
}
