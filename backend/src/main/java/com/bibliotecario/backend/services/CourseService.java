package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.CourseRequest;
import com.bibliotecario.backend.modal.dto.CourseResponse;
import com.bibliotecario.backend.modal.entites.Course;
import com.bibliotecario.backend.repositories.CourseRepository;

@Service
public class CourseService {

	@Autowired
	private CourseRepository courseRepository;

	@Transactional(readOnly = true)
	public List<CourseResponse> search(Integer nivel, String description, String classroom) {
		List<Course> result;
		if (nivel != null) {
			result = courseRepository.findByNivel(nivel);
		} else if (description != null) {
			result = courseRepository.findByDescription(description);
		} else if (classroom != null) {
			result = courseRepository.findByClassroom(classroom);
		} else {
			result = courseRepository.findAll();
		}
		return result.stream().map(CourseResponse::from).toList();
	}

	@Transactional
	public CourseResponse create(CourseRequest request) {
		Course course = new Course();
		apply(course, request);
		return CourseResponse.from(courseRepository.save(course));
	}

	@Transactional
	public CourseResponse update(Long id, CourseRequest request) {
		Course existing = courseRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Curso", id));
		apply(existing, request);
		return CourseResponse.from(courseRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!courseRepository.existsById(id)) {
			throw new NotFoundException("Curso", id);
		}
		courseRepository.deleteById(id);
	}

	private void apply(Course course, CourseRequest request) {
		course.setDescription(request.description());
		course.setClassroom(request.classroom());
		course.setRunner(request.runner());
		course.setNivel(request.nivel());
	}
}
