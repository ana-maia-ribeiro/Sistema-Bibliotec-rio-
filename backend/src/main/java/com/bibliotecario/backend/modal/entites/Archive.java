package com.bibliotecario.backend.modal.entites;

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
@Table(name = "Archive")
public class Archive {
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "bookcase_id", nullable = false)
	private Bookcase bookcase;

	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "publisher_id", nullable = false)
	private Publisher publisher;
	
	@Column(nullable = false)
	private Integer quantity;
	
	@NotNull
	@Column(nullable = false)
	private String title;
	
	private String subtitle;
	
	@NotNull
	@Column(nullable = false)
	private Integer year;
	
	@NotNull
	@Column(nullable = false)
	private Integer edition;
	
	private String location;
	
	private Integer volume;
	
	@NotNull
	@Column(nullable = false)
	private String author;
	
	@NotNull
	@ManyToOne(optional = false)
	@JoinColumn(name = "typebook_id", nullable = false)
	private TypeBook typebook;
	
	public Archive() {
		
	}

	public Archive(Long id, Bookcase bookcase, Publisher publisher, Integer quantity, String title,
			TypeBook typebook,Integer year, Integer edition, String location, Integer volume, String author, String subtitle) {
		this.id = id;
		this.bookcase = bookcase;
		this.publisher = publisher;
		this.quantity = quantity;
		this.title = title;
		this.typebook = typebook;
		this.year = year;
		this.edition = edition;
		this.location = location;
		this.volume = volume;
		this.author = author;
		this.subtitle = subtitle;
	}

	public Long getId() {
		return id;
	}

	public Bookcase getBookcase() {
		return bookcase;
	}

	public void setBookcase(Bookcase bookcase) {
		this.bookcase = bookcase;
	}

	public Publisher getPublisher() {
		return publisher;
	}

	public void setPublisher(Publisher publisher) {
		this.publisher = publisher;
	}

	public Integer getQuantity() {
		return quantity;
	}

	public void setQuantity(Integer quantity) {
		this.quantity = quantity;
	}

	public String getTitle() {
		return title;
	}

	public void setTitle(String title) {
		this.title = title;
	}

	public TypeBook getTypebook() {
		return typebook;
	}

	public void setTypebook(TypeBook typebook) {
		this.typebook = typebook;
	}

	public Integer getYear() {
		return year;
	}

	public void setYear(Integer year) {
		this.year = year;
	}

	public Integer getEdition() {
		return edition;
	}

	public void setEdition(Integer edition) {
		this.edition = edition;
	}

	public String getLocation() {
		return location;
	}

	public void setLocation(String location) {
		this.location = location;
	}

	public Integer getVolume() {
		return volume;
	}

	public void setVolume(Integer volume) {
		this.volume = volume;
	}

	public String getAuthor() {
		return author;
	}

	public void setAuthor(String author) {
		this.author = author;
	}

	public String getSubtitle() {
		return subtitle;
	}

	public void setSubtitle(String subtitle) {
		this.subtitle = subtitle;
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
		Archive other = (Archive) obj;
		return Objects.equals(id, other.id);
	}
	
	

}
