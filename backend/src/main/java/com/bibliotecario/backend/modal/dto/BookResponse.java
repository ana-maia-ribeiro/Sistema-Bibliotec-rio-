package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Book;

public record BookResponse(
		Long id,
		Integer code,
		Long archiveId,
		String title,
		String author) {

	public static BookResponse from(Book b) {
		return new BookResponse(
				b.getId(),
				b.getCode(),
				b.getArchive().getId(),
				b.getArchive().getTitle(),
				b.getArchive().getAuthor());
	}
}
