package com.bibliotecario.backend.resources;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.bibliotecario.backend.modal.dto.BorrowRequest;
import com.bibliotecario.backend.modal.dto.BorrowResponse;
import com.bibliotecario.backend.services.BorrowService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/borrows")
public class BorrowController {

	@Autowired
	private BorrowService borrowService;

	@GetMapping
	public List<BorrowResponse> search(@RequestParam(required = false) String ra,
			@RequestParam(required = false) Integer book,
			@RequestParam(required = false) String librarian) {
		return borrowService.search(ra, book, librarian);
	}

	@PostMapping
	public ResponseEntity<BorrowResponse> insert(@Valid @RequestBody BorrowRequest request) {
		BorrowResponse saved = borrowService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public BorrowResponse update(@PathVariable Long id, @Valid @RequestBody BorrowRequest request) {
		return borrowService.update(id, request);
	}
}
