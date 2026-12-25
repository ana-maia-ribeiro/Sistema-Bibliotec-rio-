package com.bibliotecario.backend.resources;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.bibliotecario.backend.modal.dto.StockEntryRequest;
import com.bibliotecario.backend.modal.dto.StockEntryResponse;
import com.bibliotecario.backend.services.StockEntryService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/stock-entries")
public class StockEntryController {

	@Autowired
	private StockEntryService stockEntryService;

	@GetMapping
	public List<StockEntryResponse> search(
			@RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
			@RequestParam(required = false) Long archive) {
		return stockEntryService.search(date, archive);
	}

	@PostMapping
	public ResponseEntity<StockEntryResponse> insert(@Valid @RequestBody StockEntryRequest request) {
		StockEntryResponse saved = stockEntryService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}
}
