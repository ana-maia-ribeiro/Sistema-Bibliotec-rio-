package com.bibliotecario.backend.modal.entites;

import java.time.LocalTime;
import java.util.Objects;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import com.fasterxml.jackson.annotation.JsonIgnore;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.validation.constraints.NotNull;

@Entity
@Table(name = "Librarian")
public class Librarian {
	
	
	@Id
	@GeneratedValue(strategy = GenerationType.IDENTITY)
	private Long id;
	
	
	@NotNull
	private String name;
	
	@NotNull
	@Column(unique = true)
	private String email;

	@JsonIgnore
	@Column(length = 100)
	private String password;

	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(nullable = false, length = 20)
	private Role role = Role.LIBRARIAN;

	@JsonIgnore
	@Column(name = "token_version", nullable = false)
	private Integer tokenVersion = 0;

	@NotNull
	private LocalTime entrance;
	
	@NotNull
	@Column(name = "`exit`")
	private LocalTime exit;
	
	public Librarian() {
		
	}

	public Librarian(Long id, @NotNull String name, @NotNull String email, @NotNull LocalTime entrance, @NotNull LocalTime exit) {
		this.id = id;
		this.name = name;
		this.email = email;
		this.entrance = entrance;
		this.exit = exit;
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

	public String getPassword() {
		return password;
	}

	public void setPassword(String password) {
		this.password = password;
	}

	public Role getRole() {
		return role;
	}

	public void setRole(Role role) {
		this.role = role;
	}

	public Integer getTokenVersion() {
		return tokenVersion;
	}

	public void invalidateTokens() {
		this.tokenVersion = tokenVersion + 1;
	}

	public LocalTime getEntrance() {
		return entrance;
	}

	public void setEntrance(LocalTime entrance) {
		this.entrance = entrance;
	}

	public LocalTime getExit() {
		return exit;
	}

	public void setExit(LocalTime exit) {
		this.exit = exit;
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
		Librarian other = (Librarian) obj;
		return Objects.equals(id, other.id);
	}
	
	

}
