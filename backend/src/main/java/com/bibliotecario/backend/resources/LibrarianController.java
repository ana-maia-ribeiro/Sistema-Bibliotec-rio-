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

import com.bibliotecario.backend.modal.dto.LibrarianRequest;
import com.bibliotecario.backend.modal.dto.LibrarianResponse;
import com.bibliotecario.backend.services.LibrarianService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/librarians")
public class LibrarianController {

	@Autowired
	private LibrarianService librarianService;

	@GetMapping
	public List<LibrarianResponse> search(@RequestParam(required = false) String name, @RequestParam(required = false) String email) {
		return librarianService.search(name, email);
	}

	@PostMapping
	public ResponseEntity<LibrarianResponse> insert(@Valid @RequestBody LibrarianRequest request) {
		LibrarianResponse saved = librarianService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public LibrarianResponse update(@PathVariable Long id, @Valid @RequestBody LibrarianRequest request) {
		return librarianService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		librarianService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
