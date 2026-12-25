package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.TypeBookRequest;
import com.bibliotecario.backend.modal.dto.TypeBookResponse;
import com.bibliotecario.backend.modal.entites.TypeBook;
import com.bibliotecario.backend.repositories.TypeBookRepository;

@Service
public class TypeBookService {

	@Autowired
	private TypeBookRepository typeBookRepository;

	@Transactional(readOnly = true)
	public List<TypeBookResponse> search(Integer code, String description) {
		List<TypeBook> result;
		if (code != null) {
			result = typeBookRepository.findByCode(code);
		} else if (description != null) {
			result = typeBookRepository.findByDescription(description);
		} else {
			result = typeBookRepository.findAll();
		}
		return result.stream().map(TypeBookResponse::from).toList();
	}

	@Transactional
	public TypeBookResponse create(TypeBookRequest request) {
		TypeBook typeBook = new TypeBook();
		apply(typeBook, request);
		return TypeBookResponse.from(typeBookRepository.save(typeBook));
	}

	@Transactional
	public TypeBookResponse update(Long id, TypeBookRequest request) {
		TypeBook existing = typeBookRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Tipo", id));
		apply(existing, request);
		return TypeBookResponse.from(typeBookRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!typeBookRepository.existsById(id)) {
			throw new NotFoundException("Tipo", id);
		}
		typeBookRepository.deleteById(id);
	}

	private void apply(TypeBook typeBook, TypeBookRequest request) {
		typeBook.setCode(request.code());
		typeBook.setDescription(request.description());
	}
}
