package com.bibliotecario.backend.modal.entites;

import java.time.LocalDate;
import java.util.Objects;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "Borrow")
public class Borrow {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotNull
	@JoinColumn(name = "book_id", nullable = false)
	@ManyToOne(optional = false)
	private Book book;
	
	@NotNull
	@JoinColumn(name = "librarian_id", nullable = false)
	@ManyToOne(optional = false)
	private Librarian librarian;
	
	@NotNull
	@JoinColumn(name = "student_id", nullable = false)
	@ManyToOne(optional = false)
	private Student student;
	
	// Preenchida pelo servidor no POST
	@Column(nullable = false)
	private LocalDate dateborrow;
	

	// Preenchida na devolucao; vazia = livro ainda emprestado
	private LocalDate datereturn;
	
	
	
	public Borrow() {
		
	}
	
	public Borrow(Long id, @NotNull Book book, @NotNull Librarian librarian, @NotNull Student student,
			@NotNull LocalDate dateborrow, LocalDate datereturn) {
		this.id = id;
		this.book = book;
		this.librarian = librarian;
		this.student = student;
		this.dateborrow = dateborrow;
		this.datereturn = datereturn;
	}

	public Long getId() {
		return id;
	}

	public Book getBook() {
		return book;
	}

	public void setBook(Book book) {
		this.book = book;
	}

	public Librarian getLibrarian() {
		return librarian;
	}

	public void setLibrarian(Librarian librarian) {
		this.librarian = librarian;
	}

	public Student getStudent() {
		return student;
	}

	public void setStudent(Student student) {
		this.student = student;
	}

	public LocalDate getDateborrow() {
		return dateborrow;
	}

	public void setDateborrow(LocalDate dateborrow) {
		this.dateborrow = dateborrow;
	}

	public LocalDate getDatereturn() {
		return datereturn;
	}

	public void setDatereturn(LocalDate datereturn) {
		this.datereturn = datereturn;
	}

	@Override
	public int hashCode() {
		return Objects.hash(id);
	}

	@Override
	public boolean equals(Object obj) {
		if (this == obj)
			return true;
		if (obj == null)
			return false;
		if (getClass() != obj.getClass())
			return false;
		Borrow other = (Borrow) obj;
		return Objects.equals(id, other.id);
	}
	

}
