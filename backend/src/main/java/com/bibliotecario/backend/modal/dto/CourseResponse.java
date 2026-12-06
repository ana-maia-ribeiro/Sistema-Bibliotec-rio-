package com.bibliotecario.backend.modal.dto;

import com.bibliotecario.backend.modal.entites.Course;

public record CourseResponse(
		Long id,
		String description,
		String classroom,
		String runner,
		Integer nivel) {

	public static CourseResponse from(Course c) {
		return new CourseResponse(c.getId(), c.getDescription(), c.getClassroom(), c.getRunner(), c.getNivel());
	}
}
