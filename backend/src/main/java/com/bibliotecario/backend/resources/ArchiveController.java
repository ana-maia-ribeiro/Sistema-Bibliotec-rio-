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

import com.bibliotecario.backend.modal.dto.ArchiveRequest;
import com.bibliotecario.backend.modal.dto.ArchiveResponse;
import com.bibliotecario.backend.services.ArchiveService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/archives")
public class ArchiveController {

	@Autowired
	private ArchiveService archiveService;

	@GetMapping
	public List<ArchiveResponse> search(@RequestParam(required = false) String title, @RequestParam(required = false) Integer edition, @RequestParam(required = false) Integer year,
			@RequestParam(required = false) String publisher, @RequestParam(required = false) String author, @RequestParam(required = false) String subtitle) {
		return archiveService.search(title, edition, year, publisher, author, subtitle);
	}

	@PostMapping
	public ResponseEntity<ArchiveResponse> insert(@Valid @RequestBody ArchiveRequest request) {
		ArchiveResponse saved = archiveService.create(request);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.id())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	public ArchiveResponse update(@PathVariable Long id, @Valid @RequestBody ArchiveRequest request) {
		return archiveService.update(id, request);
	}

	@DeleteMapping("/{id}")
	public ResponseEntity<Void> delete(@PathVariable Long id) {
		archiveService.delete(id);
		return ResponseEntity.noContent().build();
	}
}
