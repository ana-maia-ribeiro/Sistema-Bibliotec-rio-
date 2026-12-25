package com.bibliotecario.backend.services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.UnauthorizedException;
import com.bibliotecario.backend.modal.dto.LoginRequest;
import com.bibliotecario.backend.modal.dto.LoginResponse;
import com.bibliotecario.backend.modal.dto.MeResponse;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.security.CurrentUser;
import com.bibliotecario.backend.security.TokenService;

@Service
public class AuthService {

	private static final String INVALID = "Login ou senha invalidos";

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private CurrentUser currentUser;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request) {
		String login = request.login().trim();
		if (login.contains("@")) {
			Librarian l = librarianRepository.findFirstByEmailIgnoreCase(login)
					.orElseThrow(() -> new UnauthorizedException(INVALID));
			checkPassword(request.password(), l.getPassword());
			return response(l.getEmail(), l.getId(), l.getName(), l.getRole());
		}
		Student s = studentRepository.findByCode(login.toUpperCase()).stream().findFirst()
				.orElseThrow(() -> new UnauthorizedException(INVALID));
		checkPassword(request.password(), s.getPassword());
		return response(s.getCode(), s.getId(), s.getName(), Role.STUDENT);
	}

	public MeResponse me() {
		return new MeResponse(currentUser.login(), currentUser.name(), currentUser.role());
	}

	private void checkPassword(String raw, String hash) {
		if (hash == null || !passwordEncoder.matches(raw, hash)) {
			throw new UnauthorizedException(INVALID);
		}
	}

	private LoginResponse response(String login, Long id, String name, Role role) {
		String token = tokenService.generate(login, id, name, role);
		return new LoginResponse(token, "Bearer", tokenService.getExpirationSeconds(), role, name);
	}
}
