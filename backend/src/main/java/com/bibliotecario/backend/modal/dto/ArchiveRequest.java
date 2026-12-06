package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;


public record ArchiveRequest(
		@NotBlank String title,
		String subtitle,
		@NotBlank String author,
		@NotNull Integer year,
		@NotNull Integer edition,
		Integer volume,
		String location,
		@NotNull Long bookcaseId,
		@NotNull Long publisherId,
		@NotNull Long typebookId) {
}
