package com.bibliotecario.backend.security;

import java.time.LocalTime;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;
import com.bibliotecario.backend.repositories.LibrarianRepository;

@Component
public class AdminBootstrap implements ApplicationRunner {

	private static final Logger log = LoggerFactory.getLogger(AdminBootstrap.class);

	@Autowired
	private LibrarianRepository librarianRepository;

	@Autowired
	private PasswordEncoder passwordEncoder;

	@Value("${app.admin.email}")
	private String adminEmail;

	@Value("${app.admin.password}")
	private String adminPassword;

	@Override
	@Transactional
	public void run(ApplicationArguments args) {
		if (librarianRepository.existsByRole(Role.ADMIN)) {
			return;
		}
		if (adminEmail.isBlank() || adminPassword.isBlank()) {
			log.warn("Nenhum ADMIN cadastrado. Defina ADMIN_EMAIL e ADMIN_PASSWORD no .env para criar o primeiro.");
			return;
		}
		Librarian admin = librarianRepository.findFirstByEmailIgnoreCase(adminEmail).orElseGet(() -> {
			Librarian l = new Librarian();
			l.setName("Administrador");
			l.setEmail(adminEmail);
			l.setEntrance(LocalTime.of(8, 0));
			l.setExit(LocalTime.of(18, 0));
			return l;
		});
		admin.setRole(Role.ADMIN);
		admin.setPassword(passwordEncoder.encode(adminPassword));
		librarianRepository.save(admin);
		log.info("ADMIN inicial pronto: {}", adminEmail);
	}
}
