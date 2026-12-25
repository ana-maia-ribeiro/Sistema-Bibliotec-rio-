package com.bibliotecario.backend.services;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.bibliotecario.backend.modal.dto.StockEntryRequest;
import com.bibliotecario.backend.modal.dto.StockEntryResponse;
import com.bibliotecario.backend.modal.entites.Archive;
import com.bibliotecario.backend.modal.entites.StockEntry;
import com.bibliotecario.backend.repositories.ArchiveRepository;
import com.bibliotecario.backend.repositories.StockEntryRepository;

@Service
public class StockEntryService {

	@Autowired
	private StockEntryRepository stockEntryRepository;

	@Autowired
	private ArchiveRepository archiveRepository;

	@Autowired
	private ArchiveService archiveService;

	@Autowired
	private BookService bookService;

	@Transactional(readOnly = true)
	public List<StockEntryResponse> search(LocalDate date, Long archiveId) {
		List<StockEntry> result;
		if (date != null) {
			result = stockEntryRepository.findByDate(date);
		} else if (archiveId != null) {
			result = stockEntryRepository.findByArchiveId(archiveId);
		} else {
			result = stockEntryRepository.findAll();
		}
		return result.stream().map(StockEntryResponse::from).toList();
	}

	@Transactional
	public StockEntryResponse create(StockEntryRequest request) {
		Archive archive = archiveService.findReference(request.archiveId());

		int current = archive.getQuantity() != null ? archive.getQuantity() : 0;
		archive.setQuantity(current + request.quantity());
		archiveRepository.save(archive);

		LocalDateTime now = LocalDateTime.now();
		StockEntry entry = new StockEntry();
		entry.setDate(now.toLocalDate());
		entry.setHour(now.toLocalTime().withNano(0));
		entry.setQuantity(request.quantity());
		entry.setArchive(archive);
		StockEntry saved = stockEntryRepository.save(entry);

		bookService.generateBooks(archive, request.quantity());

		return StockEntryResponse.from(saved);
	}
}
