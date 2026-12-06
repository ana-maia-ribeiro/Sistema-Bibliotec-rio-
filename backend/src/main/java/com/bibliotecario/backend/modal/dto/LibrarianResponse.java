package com.bibliotecario.backend.modal.dto;

import java.time.LocalTime;

import com.bibliotecario.backend.modal.entites.Librarian;

public record LibrarianResponse(
		Long id,
		String name,
		String email,
		LocalTime entrance,
		LocalTime exit) {

	public static LibrarianResponse from(Librarian l) {
		return new LibrarianResponse(
				l.getId(),
				l.getName(),
				l.getEmail(),
				l.getEntrance() != null ? l.getEntrance().toLocalTime() : null,
				l.getExit() != null ? l.getExit().toLocalTime() : null);
	}
}
