package com.bibliotecario.backend.resources;

import java.net.URI;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.web.servlet.support.ServletUriComponentsBuilder;

import com.bibliotecario.backend.modal.entites.Book;
import com.bibliotecario.backend.modal.entites.Borrow;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.BookRepository;
import com.bibliotecario.backend.repositories.BorrowRepository;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/borrow")
public class BorrowController {

	@Autowired
	private BorrowRepository borrowRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private LibrarianRepository librarianRepository;

	@GetMapping
	public List<Borrow> search(@RequestParam(required = false) String ra,
			@RequestParam(required = false) Integer book,
			@RequestParam(required = false) String librarian) {
		if (ra != null) {
			return borrowRepository.findByStudentCode(ra.toUpperCase());
		}
		if (book != null) {
			return borrowRepository.findByBookCode(book);
		}
		if (librarian != null) {
			return borrowRepository.findByLibrarianName(librarian);
		}
		return borrowRepository.findAll();
	}

	@PostMapping
	@Transactional
	public ResponseEntity<Borrow> insert(@Valid @RequestBody Borrow borrow) {
		Book book = findBook(borrow.getBook());
		if (borrowRepository.existsByBookIdAndDatereturnIsNull(book.getId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O livro " + book.getCode() + " ja esta emprestado");
		}

		borrow.setBook(book);
		borrow.setStudent(findStudent(borrow.getStudent()));
		borrow.setLibrarian(findLibrarian(borrow.getLibrarian()));
		borrow.setDateborrow(LocalDate.now());
		borrow.setDatereturn(null);

		Borrow saved = borrowRepository.save(borrow);
		URI location = ServletUriComponentsBuilder.fromCurrentRequest()
				.path("/{id}")
				.buildAndExpand(saved.getId())
				.toUri();
		return ResponseEntity.created(location).body(saved);
	}

	@PutMapping("/{id}")
	@Transactional
	public ResponseEntity<Borrow> update(@PathVariable Long id, @Valid @RequestBody Borrow borrow) {
		Borrow existing = borrowRepository.findById(id).orElse(null);
		if (existing == null) {
			return ResponseEntity.notFound().build();
		}

		Book book = findBook(borrow.getBook());
		boolean bookChanged = !Objects.equals(book.getId(), existing.getBook().getId());
		if (bookChanged && borrowRepository.existsByBookIdAndDatereturnIsNull(book.getId())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"O livro " + book.getCode() + " ja esta emprestado");
		}

		LocalDate dateReturn = borrow.getDatereturn();
		if (dateReturn != null && dateReturn.isBefore(existing.getDateborrow())) {
			throw new ResponseStatusException(HttpStatus.BAD_REQUEST,
					"A devolucao nao pode ser antes do emprestimo (" + existing.getDateborrow() + ")");
		}

		existing.setBook(book);
		existing.setStudent(findStudent(borrow.getStudent()));
		existing.setLibrarian(findLibrarian(borrow.getLibrarian()));
		existing.setDatereturn(dateReturn);
		return ResponseEntity.ok(borrowRepository.save(existing));
	}


	private Student findStudent(Student ref) {
		if (ref.getId() != null) {
			return studentRepository.findById(ref.getId())
					.orElseThrow(() -> badRequest("Aluno " + ref.getId() + " nao encontrado"));
		}
		if (ref.getCode() != null) {
			String ra = ref.getCode().toUpperCase();
			return studentRepository.findByCode(ra).stream().findFirst()
					.orElseThrow(() -> badRequest("Aluno com RA " + ra + " nao encontrado"));
		}
		throw badRequest("Informe o id ou o RA (code) do aluno");
	}

	private Book findBook(Book ref) {
		if (ref.getId() != null) {
			return bookRepository.findById(ref.getId())
					.orElseThrow(() -> badRequest("Livro " + ref.getId() + " nao encontrado"));
		}
		if (ref.getCode() != null) {
			return bookRepository.findByCode(ref.getCode()).stream().findFirst()
					.orElseThrow(() -> badRequest("Livro com codigo " + ref.getCode() + " nao encontrado"));
		}
		throw badRequest("Informe o id ou o codigo (code) do livro");
	}

	private Librarian findLibrarian(Librarian ref) {
		if (ref.getId() == null) {
			throw badRequest("Informe o id do bibliotecario");
		}
		return librarianRepository.findById(ref.getId())
				.orElseThrow(() -> badRequest("Bibliotecario " + ref.getId() + " nao encontrado"));
	}

	private ResponseStatusException badRequest(String message) {
		return new ResponseStatusException(HttpStatus.BAD_REQUEST, message);
	}

}
