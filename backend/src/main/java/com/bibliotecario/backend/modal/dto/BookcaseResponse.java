package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Bookcase;


public record BookcaseResponse(Long id, String hallway, String shelf, Integer number) {

	public static BookcaseResponse from(Bookcase b) {
		return new BookcaseResponse(b.getId(), b.getHallway(), b.getShelf(), b.getNumber());
	}
}
