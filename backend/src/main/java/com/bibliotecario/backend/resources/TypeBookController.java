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

import com.bibliotecario.backend.modal.dto.TypeBookRequest;
import com.bibliotecario.backend.modal.dto.TypeBookResponse;
import com.bibliotecario.backend.services.TypeBookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/book-types")
public class TypeBookController {

	@Autowired
	private TypeBookService typeBookService;

	@GetMapping
	public List<TypeBookResponse> search(@RequestParam(required = false) Integer code, @RequestParam(required = false) String description) {
		return typeBookService.search(code, description);
	}

	@PostMapping
	public ResponseEntity<TypeBookResponse> insert(@Valid @RequestBody TypeBookRequest request) {
		TypeBookResponse saved = typeBookService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public TypeBookResponse update(@PathVariable Long id, @Valid @RequestBody TypeBookRequest request) {
		return typeBookService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		typeBookService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
