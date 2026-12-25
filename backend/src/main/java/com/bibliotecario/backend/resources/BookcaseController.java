package com.bibliotecario.backend.resources;

import java.net.URI;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.bibliotecario.backend.modal.dto.BookcaseRequest;
import com.bibliotecario.backend.modal.dto.BookcaseResponse;
import com.bibliotecario.backend.services.BookcaseService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/bookcases")
public class BookcaseController {

	@Autowired
	private BookcaseService bookcaseService;

	@GetMapping
	public List<BookcaseResponse> search(@RequestParam(required = false) String hallway, @RequestParam(required = false) Integer number) {
		return bookcaseService.search(hallway, number);
	}

	@PostMapping
	public ResponseEntity<BookcaseResponse> insert(@Valid @RequestBody BookcaseRequest request) {
		BookcaseResponse saved = bookcaseService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public BookcaseResponse update(@PathVariable Long id, @Valid @RequestBody BookcaseRequest request) {
		return bookcaseService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		bookcaseService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
