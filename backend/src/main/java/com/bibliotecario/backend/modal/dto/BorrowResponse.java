package com.bibliotecario.backend.modal.dto;

import java.time.LocalDate;

import com.bibliotecario.backend.modal.entites.Borrow;

public record BorrowResponse(
		Long id,
		LocalDate dateborrow,
		LocalDate datereturn,
		boolean returned,
		String studentCode,
		String studentName,
		Integer bookCode,
		String bookTitle,
		Long librarianId,
		String librarianName) {

	public static BorrowResponse from(Borrow b) {
		return new BorrowResponse(
				b.getId(),
				b.getDateborrow(),
				b.getDatereturn(),
				b.getDatereturn() != null,
				b.getStudent().getCode(),
				b.getStudent().getName(),
				b.getBook().getCode(),
				b.getBook().getArchive().getTitle(),
				b.getLibrarian().getId(),
				b.getLibrarian().getName());
	}
}
