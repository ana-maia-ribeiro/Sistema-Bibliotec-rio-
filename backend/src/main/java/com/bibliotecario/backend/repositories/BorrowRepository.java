package com.bibliotecario.backend.repositories;

import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;

import com.bibliotecario.backend.modal.entites.Borrow;

public interface BorrowRepository extends JpaRepository<Borrow, Long> {

	List<Borrow> findByStudentCode(String code);
	
	List<Borrow> findByBookCode(Integer code);

	List<Borrow> findByLibrarianName(String name);

	boolean existsByBookIdAndDatereturnIsNull(Long bookId);

}
