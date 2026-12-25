package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.LibrarianRequest;
import com.bibliotecario.backend.modal.dto.LibrarianResponse;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.repositories.LibrarianRepository;

@Service
public class LibrarianService {

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Transactional(readOnly = true)
	public List<LibrarianResponse> search(String name, String email) {
		List<Librarian> result;
		if (name != null) {
			result = librarianRepository.findByName(name);
		} else if (email != null) {
			result = librarianRepository.findByEmail(email);
		} else {
			result = librarianRepository.findAll();
		}
		return result.stream().map(LibrarianResponse::from).toList();
	}

	@Transactional
	public LibrarianResponse create(LibrarianRequest request) {
		if (isBlank(request.password())) {
			throw new BusinessException("A senha e obrigatoria no cadastro");
		}
		Librarian librarian = new Librarian();
		librarian.setRole(Role.LIBRARIAN);
		apply(librarian, request);
		return LibrarianResponse.from(librarianRepository.save(librarian));
	}

	@Transactional
	public LibrarianResponse update(Long id, LibrarianRequest request) {
		Librarian existing = librarianRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Bibliotecario", id));
		if (existing.getRole() == Role.ADMIN && request.role() == Role.LIBRARIAN) {
			checkNotLastAdmin();
		}
		apply(existing, request);
		return LibrarianResponse.from(librarianRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		Librarian existing = librarianRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Bibliotecario", id));
		if (existing.getRole() == Role.ADMIN) {
			checkNotLastAdmin();
		}
		librarianRepository.delete(existing);
	}

	private void apply(Librarian librarian, LibrarianRequest request) {
		if (!request.exit().isAfter(request.entrance())) {
			throw new BusinessException("O horario de saida deve ser depois do horario de entrada");
		}
		if (request.role() == Role.STUDENT) {
			throw new BusinessException("Perfil de bibliotecario deve ser ADMIN ou LIBRARIAN");
		}
		librarian.setName(request.name());
		librarian.setEmail(request.email());
		librarian.setEntrance(request.entrance());
		librarian.setExit(request.exit());
		if (request.role() != null) {
			librarian.setRole(request.role());
		}
		if (!isBlank(request.password())) {
			librarian.setPassword(passwordEncoder.encode(request.password()));
		}
	}

	private void checkNotLastAdmin() {
		if (librarianRepository.countByRole(Role.ADMIN) <= 1) {
			throw new BusinessException("Este e o unico ADMIN do sistema e nao pode ser removido ou rebaixado");
		}
	}

	private static boolean isBlank(String s) {
		return s == null || s.isBlank();
	}
}
