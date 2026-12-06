package com.bibliotecario.backend.modal.dto;

import java.time.LocalDate;
import java.time.LocalTime;

import com.bibliotecario.backend.modal.entites.StockEntry;

public record StockEntryResponse(
		Long id,
		LocalDate date,
		LocalTime hour,
		Integer quantity,
		Long archiveId,
		String archiveTitle) {

	public static StockEntryResponse from(StockEntry s) {
		return new StockEntryResponse(
				s.getId(),
				s.getDate(),
				s.getHour(),
				s.getQuantity(),
				s.getArchive().getId(),
				s.getArchive().getTitle());
	}
}
