package com.bibliotecario.backend.repositories;

import java.util.List;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bibliotecario.backend.modal.entites.Librarian;
import com.bibliotecario.backend.modal.entites.Role;

public interface LibrarianRepository extends JpaRepository<Librarian, Long>{

	List<Librarian> findByName(String name);

	List<Librarian> findByEmail(String email);

	Optional<Librarian> findFirstByEmailIgnoreCase(String email);

	boolean existsByRole(Role role);

	long countByRole(Role role);

}
