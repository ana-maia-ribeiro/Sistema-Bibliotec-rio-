package com.bibliotecario.backend.modal.dto;

import java.time.LocalDate;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BorrowRequest(
		@NotBlank String studentCode,
		@NotNull Integer bookCode,
		@NotNull Long librarianId,
		LocalDate datereturn) {
}
