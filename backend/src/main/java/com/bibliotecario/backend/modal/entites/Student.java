package com.bibliotecario.backend.modal.entites;

import java.util.Objects;

import com.fasterxml.jackson.annotation.JsonIgnore;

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
@Table(name = "student")
public class Student {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	@NotNull
	private String name;
	
	private String email;
	
	@Column(nullable = false, unique = true, length = 5)
	private String code;
	
	@NotNull
	private Integer semester;

	@JsonIgnore
	@Column(length = 100)
	private String password;

	@JsonIgnore
	@Column(name = "token_version", nullable = false)
	private Integer tokenVersion = 0;

	@NotNull
	@JoinColumn(name = "id_course", nullable = false)
	@ManyToOne
	private Course course;
	
	public Student() {

	}

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Integer getTokenVersion() {
		return tokenVersion;
	}

	public void invalidateTokens() {
		this.tokenVersion = tokenVersion + 1;
	}

	public Student(Long id, @NotNull String name, String email, @NotNull String code, @NotNull Integer semester,
			@NotNull Course course) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.code = code;
		this.semester = semester;
		this.course = course;
	}

	public Long getId() {
		return id;
	}

	public String getName() {
		return name;
	}

	public void setName(String name) {
		this.name = name;
	}

	public String getEmail() {
		return email;
	}

	public void setEmail(String email) {
		this.email = email;
	}

	public String getCode() {
		return code;
	}

	public void setCode(String code) {
		this.code = code;
	}

	public Integer getSemester() {
		return semester;
	}

	public void setSemester(Integer semester) {
		this.semester = semester;
	}

	public Course getCourse() {
		return course;
	}

	public void setCourse(Course course) {
		this.course = course;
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
		Student other = (Student) obj;
		return Objects.equals(id, other.id);
	}
	
	

}
