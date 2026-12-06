package com.bibliotecario.backend.modal.dto;

import jakarta.validation.constraints.NotNull;


public record BookRequest(
		@NotNull Long archiveId) {
}
