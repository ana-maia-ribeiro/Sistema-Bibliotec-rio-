package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.BookcaseRequest;
import com.bibliotecario.backend.modal.dto.BookcaseResponse;
import com.bibliotecario.backend.modal.entites.Bookcase;
import com.bibliotecario.backend.repositories.BookcaseRepository;

@Service
public class BookcaseService {

	@Autowired
	private BookcaseRepository bookcaseRepository;

	@Transactional(readOnly = true)
	public List<BookcaseResponse> search(String hallway, Integer number) {
		List<Bookcase> result;
		if (hallway != null) {
			result = bookcaseRepository.findByHallwayContainingIgnoreCase(hallway);
		} else if (number != null) {
			result = bookcaseRepository.findByNumber(number);
		} else {
			result = bookcaseRepository.findAll();
		}
		return result.stream().map(BookcaseResponse::from).toList();
	}

	@Transactional
	public BookcaseResponse create(BookcaseRequest request) {
		Bookcase bookcase = new Bookcase();
		apply(bookcase, request);
		return BookcaseResponse.from(bookcaseRepository.save(bookcase));
	}

	@Transactional
	public BookcaseResponse update(Long id, BookcaseRequest request) {
		Bookcase existing = bookcaseRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Estante", id));
		apply(existing, request);
		return BookcaseResponse.from(bookcaseRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!bookcaseRepository.existsById(id)) {
			throw new NotFoundException("Estante", id);
		}
		bookcaseRepository.deleteById(id);
	}

	private void apply(Bookcase bookcase, BookcaseRequest request) {
		bookcase.setHallway(request.hallway());
		bookcase.setShelf(request.shelf());
		bookcase.setNumber(request.number());
	}
}
