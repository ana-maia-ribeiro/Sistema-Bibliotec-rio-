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

import com.bibliotecario.backend.modal.dto.PublisherRequest;
import com.bibliotecario.backend.modal.dto.PublisherResponse;
import com.bibliotecario.backend.services.PublisherService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/publishers")
public class PublisherController {

	@Autowired
	private PublisherService publisherService;

	@GetMapping
	public List<PublisherResponse> search(@RequestParam(required = false) Integer code, @RequestParam(required = false) String description) {
		return publisherService.search(code, description);
	}

	@PostMapping
	public ResponseEntity<PublisherResponse> insert(@Valid @RequestBody PublisherRequest request) {
		PublisherResponse saved = publisherService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public PublisherResponse update(@PathVariable Long id, @Valid @RequestBody PublisherRequest request) {
		return publisherService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		publisherService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
