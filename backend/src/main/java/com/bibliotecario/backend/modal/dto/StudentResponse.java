package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Student;

public record StudentResponse(
		Long id,
		String code,
		String name,
		String email,
		Integer semester,
		CourseResponse course) {

	public static StudentResponse from(Student s) {
		return new StudentResponse(
				s.getId(),
				s.getCode(),
				s.getName(),
				s.getEmail(),
				s.getSemester(),
				CourseResponse.from(s.getCourse()));
	}
}
