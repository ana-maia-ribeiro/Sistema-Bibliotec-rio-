package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.PublisherRequest;
import com.bibliotecario.backend.modal.dto.PublisherResponse;
import com.bibliotecario.backend.modal.entites.Publisher;
import com.bibliotecario.backend.repositories.PublisherRepository;

@Service
public class PublisherService {

	@Autowired
	private PublisherRepository publisherRepository;

	@Transactional(readOnly = true)
	public List<PublisherResponse> search(Integer code, String description) {
		List<Publisher> result;
		if (code != null) {
			result = publisherRepository.findByCode(code);
		} else if (description != null) {
			result = publisherRepository.findByDescriptionContainingIgnoreCase(description);
		} else {
			result = publisherRepository.findAll();
		}
		return result.stream().map(PublisherResponse::from).toList();
	}

	@Transactional
	public PublisherResponse create(PublisherRequest request) {
		Publisher publisher = new Publisher();
		apply(publisher, request);
		return PublisherResponse.from(publisherRepository.save(publisher));
	}

	@Transactional
	public PublisherResponse update(Long id, PublisherRequest request) {
		Publisher existing = publisherRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Editora", id));
		apply(existing, request);
		return PublisherResponse.from(publisherRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!publisherRepository.existsById(id)) {
			throw new NotFoundException("Editora", id);
		}
		publisherRepository.deleteById(id);
	}

	private void apply(Publisher publisher, PublisherRequest request) {
		publisher.setCode(request.code());
		publisher.setDescription(request.description());
	}
}
