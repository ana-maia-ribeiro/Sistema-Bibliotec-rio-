package com.bibliotecario.backend.modal.dto;

import java.time.LocalTime;

import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;

public record LibrarianResponse(
		Long id,
		String name,
		String email,
		LocalTime entrance,
		LocalTime exit,
		Role role) {

	public static LibrarianResponse from(Librarian l) {
		return new LibrarianResponse(
				l.getId(),
				l.getName(),
				l.getEmail(),
				l.getEntrance(),
				l.getExit(),
				l.getRole());
	}
}
