package com.bibliotecario.backend.services;

import java.security.SecureRandom;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.StudentRequest;
import com.bibliotecario.backend.modal.dto.StudentResponse;
import com.bibliotecario.backend.modal.entites.Student;
import com.bibliotecario.backend.repositories.CourseRepository;
import com.bibliotecario.backend.repositories.StudentRepository;
import com.bibliotecario.backend.security.PasswordHasher;

@Service
public class StudentService {

	private static final String CHARS = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789";
	private static final int LENGTH = 5;
	private static final int MAX_ATTEMPTS = 20;

	private final SecureRandom random = new SecureRandom();

	@Autowired
	private StudentRepository studentRepository;

	@Autowired
	private CourseRepository courseRepository;

	@Autowired
	private PasswordHasher passwordHasher;

	@Transactional(readOnly = true)
	public List<StudentResponse> search(String code, String name, String email) {
		List<Student> result;
		if (code != null) {
			result = studentRepository.findByCode(code.toUpperCase());
		} else if (name != null) {
			result = studentRepository.findByName(name);
		} else if (email != null) {
			result = studentRepository.findByEmail(email);
		} else {
			result = studentRepository.findAll();
		}
		return result.stream().map(StudentResponse::from).toList();
	}

	@Transactional
	public StudentResponse create(StudentRequest request) {
		if (request.password() == null || request.password().isBlank()) {
			throw new BusinessException("A senha e obrigatoria no cadastro");
		}
		Student student = new Student();
		apply(student, request);
		student.setCode(generateCode());
		return StudentResponse.from(studentRepository.save(student));
	}

	@Transactional
	public StudentResponse update(Long id, StudentRequest request) {
		Student existing = studentRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Aluno", id));
		apply(existing, request);
		return StudentResponse.from(studentRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!studentRepository.existsById(id)) {
			throw new NotFoundException("Aluno", id);
		}
		studentRepository.deleteById(id);
	}

	private void apply(Student student, StudentRequest request) {
		student.setName(request.name());
		student.setEmail(request.email());
		student.setSemester(request.semester());
		student.setCourse(courseRepository.findById(request.courseId())
				.orElseThrow(() -> new BusinessException("Curso " + request.courseId() + " nao encontrado")));
		if (request.password() != null && !request.password().isBlank()) {
			student.setPassword(passwordHasher.hash(request.password()));
			if (student.getId() != null) {
				student.invalidateTokens();
			}
		}
	}

	private String generateCode() {
		for (int attempt = 0; attempt < MAX_ATTEMPTS; attempt++) {
			String code = randomCode();
			if (!studentRepository.existsByCode(code)) {
				return code;
			}
		}
		throw new ResponseStatusException(HttpStatus.CONFLICT,
				"Nao foi possivel gerar um RA unico, tente novamente");
	}

	private String randomCode() {
		StringBuilder sb = new StringBuilder(LENGTH);
		for (int i = 0; i < LENGTH; i++) {
			sb.append(CHARS.charAt(random.nextInt(CHARS.length())));
		}
		return sb.toString();
	}
}
