package com.bibliotecario.backend.services;

import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.exceptions.BusinessException;
import com.bibliotecario.backend.exceptions.NotFoundException;
import com.bibliotecario.backend.modal.dto.ArchiveRequest;
import com.bibliotecario.backend.modal.dto.ArchiveResponse;
import com.bibliotecario.backend.modal.entites.Archive;
import com.bibliotecario.backend.repositories.ArchiveRepository;
import com.bibliotecario.backend.repositories.BookcaseRepository;
import com.bibliotecario.backend.repositories.PublisherRepository;
import com.bibliotecario.backend.repositories.TypeBookRepository;

@Service
public class ArchiveService {

	@Autowired
	private ArchiveRepository archiveRepository;

	@Autowired
	private BookcaseRepository bookcaseRepository;

	@Autowired
	private PublisherRepository publisherRepository;

	@Autowired
	private TypeBookRepository typeBookRepository;

	@Transactional(readOnly = true)
	public List<ArchiveResponse> search(String title, Integer edition, Integer year, String publisher,
			String author, String subtitle) {
		List<Archive> result;
		if (title != null) {
			result = archiveRepository.findByTitle(title);
		} else if (edition != null) {
			result = archiveRepository.findByEdition(edition);
		} else if (year != null) {
			result = archiveRepository.findByYear(year);
		} else if (publisher != null) {
			result = archiveRepository.findByPublisherDescriptionContainingIgnoreCase(publisher);
		} else if (author != null) {
			result = archiveRepository.findByAuthor(author);
		} else if (subtitle != null) {
			result = archiveRepository.findBySubtitle(subtitle);
		} else {
			result = archiveRepository.findAll();
		}
		return result.stream().map(ArchiveResponse::from).toList();
	}

	@Transactional
	public ArchiveResponse create(ArchiveRequest request) {
		Archive archive = new Archive();
		apply(archive, request);
		archive.setQuantity(0);
		return ArchiveResponse.from(archiveRepository.save(archive));
	}

	@Transactional
	public ArchiveResponse update(Long id, ArchiveRequest request) {
		Archive existing = archiveRepository.findById(id)
				.orElseThrow(() -> new NotFoundException("Lote", id));
		apply(existing, request);
		return ArchiveResponse.from(archiveRepository.save(existing));
	}

	@Transactional
	public void delete(Long id) {
		if (!archiveRepository.existsById(id)) {
			throw new NotFoundException("Lote", id);
		}
		archiveRepository.deleteById(id);
	}

	@Transactional(readOnly = true)
	public Archive findReference(Long id) {
		return archiveRepository.findById(id)
				.orElseThrow(() -> new BusinessException("Lote " + id + " nao encontrado"));
	}

	private void apply(Archive archive, ArchiveRequest request) {
		archive.setTitle(request.title());
		archive.setSubtitle(request.subtitle());
		archive.setAuthor(request.author());
		archive.setYear(request.year());
		archive.setEdition(request.edition());
		archive.setVolume(request.volume());
		archive.setLocation(request.location());
		archive.setBookcase(bookcaseRepository.findById(request.bookcaseId())
				.orElseThrow(() -> new BusinessException("Estante " + request.bookcaseId() + " nao encontrada")));
		archive.setPublisher(publisherRepository.findById(request.publisherId())
				.orElseThrow(() -> new BusinessException("Editora " + request.publisherId() + " nao encontrada")));
		archive.setTypebook(typeBookRepository.findById(request.typebookId())
				.orElseThrow(() -> new BusinessException("Tipo " + request.typebookId() + " nao encontrado")));
	}
}
