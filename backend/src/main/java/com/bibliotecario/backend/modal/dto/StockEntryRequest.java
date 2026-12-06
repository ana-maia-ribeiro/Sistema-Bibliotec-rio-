package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record StockEntryRequest(
		@NotNull Long archiveId,
		@NotNull @Positive Integer quantity) {
}
