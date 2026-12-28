package com.bibliotecario.backend.services;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.UnauthorizedException;
import com.bibliotecario.backend.modal.dto.ChangePasswordRequest;
import com.bibliotecario.backend.modal.dto.LoginRequest;
import com.bibliotecario.backend.modal.dto.LoginResponse;
import com.bibliotecario.backend.modal.dto.MeResponse;
import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.LibrarianRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.security.CurrentUser;
import com.bibliotecario.backend.security.LoginAttemptService;
import com.bibliotecario.backend.security.PasswordHasher;
import com.bibliotecario.backend.security.TokenService;

@Service
public class AuthService {

	private static final String INVALID = "Login ou senha invalidos";

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private PasswordHasher passwordHasher;

	@Autowired
	private TokenService tokenService;

	@Autowired
	private CurrentUser currentUser;

	@Autowired
	private LoginAttemptService loginAttempts;

	@Transactional(readOnly = true)
	public LoginResponse login(LoginRequest request, String ip) {
		String login = request.login().trim();
		loginAttempts.checkAllowed(login, ip);

		if (login.contains("@")) {
			Optional<Librarian> found = librarianRepository.findFirstByEmailIgnoreCase(login);
			if (found.isEmpty()) {
				passwordHasher.simulateCheck(request.password());
				throw failure(login, ip);
			}
			Librarian l = found.get();
			if (!passwordHasher.matches(request.password(), l.getPassword())) {
				throw failure(login, ip);
			}
			loginAttempts.recordSuccess(login);
			return response(l.getEmail(), l.getId(), l.getName(), l.getRole(), l.getTokenVersion());
		}

		Optional<Student> found = studentRepository.findByCode(login.toUpperCase()).stream().findFirst();
		if (found.isEmpty()) {
			passwordHasher.simulateCheck(request.password());
			throw failure(login, ip);
		}
		Student s = found.get();
		if (!passwordHasher.matches(request.password(), s.getPassword())) {
			throw failure(login, ip);
		}
		loginAttempts.recordSuccess(login);
		return response(s.getCode(), s.getId(), s.getName(), Role.STUDENT, s.getTokenVersion());
	}

	public MeResponse me() {
		return new MeResponse(currentUser.login(), currentUser.name(), currentUser.role());
	}

	@Transactional
	public void logout() {
		if (currentUser.isStudent()) {
			Student s = currentStudent();
			s.invalidateTokens();
			studentRepository.save(s);
		} else {
			Librarian l = currentLibrarian();
			l.invalidateTokens();
			librarianRepository.save(l);
		}
	}

	@Transactional
	public LoginResponse changePassword(ChangePasswordRequest request, String ip) {
		String login = currentUser.login();
		loginAttempts.checkAllowed(login, ip);
		if (request.currentPassword().equals(request.newPassword())) {
			throw new BusinessException("A nova senha deve ser diferente da atual");
		}

		if (currentUser.isStudent()) {
			Student s = currentStudent();
			checkCurrentPassword(request.currentPassword(), s.getPassword(), login, ip);
			s.setPassword(passwordHasher.hash(request.newPassword()));
			s.invalidateTokens();
			studentRepository.save(s);
			return response(s.getCode(), s.getId(), s.getName(), Role.STUDENT, s.getTokenVersion());
		}

		Librarian l = currentLibrarian();
		checkCurrentPassword(request.currentPassword(), l.getPassword(), login, ip);
		l.setPassword(passwordHasher.hash(request.newPassword()));
		l.invalidateTokens();
		librarianRepository.save(l);
		return response(l.getEmail(), l.getId(), l.getName(), l.getRole(), l.getTokenVersion());
	}

	private void checkCurrentPassword(String raw, String hash, String login, String ip) {
		if (!passwordHasher.matches(raw, hash)) {
			loginAttempts.recordFailure(login, ip);
			throw new BusinessException("Senha atual incorreta");
		}
		loginAttempts.recordSuccess(login);
	}

	private Student currentStudent() {
		return studentRepository.findById(currentUser.userId())
				.orElseThrow(() -> new UnauthorizedException("Usuario nao encontrado"));
	}

	private Librarian currentLibrarian() {
		return librarianRepository.findById(currentUser.userId())
				.orElseThrow(() -> new UnauthorizedException("Usuario nao encontrado"));
	}

	private UnauthorizedException failure(String login, String ip) {
		loginAttempts.recordFailure(login, ip);
		return new UnauthorizedException(INVALID);
	}

	private LoginResponse response(String login, Long id, String name, Role role, Integer tokenVersion) {
		String token = tokenService.generate(login, id, name, role, tokenVersion);
		return new LoginResponse(token, "Bearer", tokenService.getExpirationSeconds(), role, name);
	}
}
