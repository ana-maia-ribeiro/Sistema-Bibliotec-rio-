package com.bibliotecario.backend.services;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.BorrowRequest;
import com.bibliotecario.backend.modal.dto.BorrowResponse;
import com.bibliotecario.backend.modal.entites.Book;
import com.bibliotecario.backend.modal.entites.Borrow;
import com.bibliotecario.backend.repositories.BookRepository;
import com.bibliotecario.backend.repositories.BorrowRepository;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.security.CurrentUser;

@Service
public class BorrowService {

	@Autowired
	private BorrowRepository borrowRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private BookRepository bookRepository;

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private CurrentUser currentUser;

	@Transactional(readOnly = true)
	public List<BorrowResponse> search(String ra, Integer bookCode, String librarianName) {
		if (currentUser.isStudent()) {
			return borrowRepository.findByStudentCode(currentUser.login()).stream()
					.filter(b -> bookCode == null || Objects.equals(b.getBook().getCode(), bookCode))
					.map(BorrowResponse::from).toList();
		}
		List<Borrow> result;
		if (ra != null) {
			result = borrowRepository.findByStudentCode(ra.toUpperCase());
		} else if (bookCode != null) {
			result = borrowRepository.findByBookCode(bookCode);
		} else if (librarianName != null) {
			result = borrowRepository.findByLibrarianName(librarianName);
		} else {
			result = borrowRepository.findAll();
		}
		return result.stream().map(BorrowResponse::from).toList();
	}

	@Transactional
	public BorrowResponse create(BorrowRequest request) {
		Book book = findBook(request.bookCode());
		checkAvailable(book);

		Borrow borrow = new Borrow();
		borrow.setBook(book);
		apply(borrow, request);
		borrow.setDateborrow(LocalDate.now());
		borrow.setDatereturn(null);
		return BorrowResponse.from(borrowRepository.save(borrow));
	}

	@Transactional
	public BorrowResponse update(Long id, BorrowRequest request) {
		Borrow existing = borrowRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Emprestimo", id));

		Book book = findBook(request.bookCode());
		if (!Objects.equals(book.getId(), existing.getBook().getId())) {
			checkAvailable(book);
		}

		LocalDate dateReturn = request.datereturn();
		if (dateReturn != null && dateReturn.isBefore(existing.getDateborrow())) {
			throw new BusinessException(
					"A devolucao nao pode ser antes do emprestimo (" + existing.getDateborrow() + ")");
		}

		existing.setBook(book);
		apply(existing, request);
		existing.setDatereturn(dateReturn);
		return BorrowResponse.from(borrowRepository.save(existing));
	}

	private void checkAvailable(Book book) {
		if (borrowRepository.existsByBookIdAndDatereturnIsNull(book.getId())) {
			throw new BusinessException("O livro " + book.getCode() + " ja esta emprestado");
		}
	}

	private void apply(Borrow borrow, BorrowRequest request) {
		String ra = request.studentCode().toUpperCase();
		borrow.setStudent(studentRepository.findByCode(ra).stream().findFirst()
				.orElseThrow(() -> new BusinessException("Aluno com RA " + ra + " nao encontrado")));
		borrow.setLibrarian(librarianRepository.findById(request.librarianId())
				.orElseThrow(() -> new BusinessException("Bibliotecario " + request.librarianId() + " nao encontrado")));
	}

	private Book findBook(Integer code) {
		return bookRepository.findByCode(code).stream().findFirst()
				.orElseThrow(() -> new BusinessException("Livro com codigo " + code + " nao encontrado"));
	}
}
