package com.bibliotecario.backend.resources;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import com.bibliotecario.backend.modal.dto.BookRequest;
import com.bibliotecario.backend.modal.dto.BookResponse;
import com.bibliotecario.backend.services.BookService;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/books")
public class BookCollectionController {

	@Autowired
	private BookService bookService;

	@GetMapping
	public List<BookResponse> search(@RequestParam(required = false) Integer code,
			@RequestParam(required = false) Long archive) {
		return bookService.search(code, archive);
	}

	@PostMapping
	public ResponseEntity<List<BookResponse>> insert(@Valid @RequestBody BookRequest request) {
		return ResponseEntity.status(HttpStatus.CREATED).body(bookService.generateMissing(request));
	}
}
