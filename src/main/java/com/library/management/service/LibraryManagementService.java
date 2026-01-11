package com.library.management.service;

import com.library.management.dto.request.LibraryRequest;
import com.library.management.dto.response.LibraryResponse;
import com.library.management.entity.Library;
import com.library.management.repository.LibraryRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class LibraryManagementService {

    private static final Logger logger = LoggerFactory.getLogger(LibraryManagementService.class);

    @Autowired
    private LibraryRepository libraryRepository;

    @Autowired
    private AuditService auditService;

    @Transactional
    @CacheEvict(value = "libraries", allEntries = true)
    public LibraryResponse createLibrary(LibraryRequest request, String performedBy) {
        if (libraryRepository.existsByName(request.getName())) {
            throw new RuntimeException("Library with name already exists: " + request.getName());
        }

        Library library = new Library();
        library.setName(request.getName());
        library.setAddress(request.getAddress());
        library.setCity(request.getCity());
        library.setState(request.getState());
        library.setZipCode(request.getZipCode());
        library.setPhone(request.getPhone());
        library.setEmail(request.getEmail());
        library.setDescription(request.getDescription());

        library = libraryRepository.save(library);

        auditService.logAction("LIBRARY_CREATED", performedBy,
                "Library created: " + library.getName(), "LIBRARY", library.getId());

        logger.info("Library created: {}", library.getName());

        return mapToResponse(library);
    }

    @Cacheable(value = "libraries", key = "#id")
    public LibraryResponse getLibraryById(Long id) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Library not found with id: " + id));
        return mapToResponse(library);
    }

    public Page<LibraryResponse> getAllLibraries(Pageable pageable) {
        return libraryRepository.findAll(pageable).map(this::mapToResponse);
    }

    public List<LibraryResponse> getAllLibraries() {
        return libraryRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = "libraries", allEntries = true)
    public LibraryResponse updateLibrary(Long id, LibraryRequest request, String performedBy) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Library not found with id: " + id));

        if (!library.getName().equals(request.getName()) && libraryRepository.existsByName(request.getName())) {
            throw new RuntimeException("Library with name already exists: " + request.getName());
        }

        library.setName(request.getName());
        library.setAddress(request.getAddress());
        library.setCity(request.getCity());
        library.setState(request.getState());
        library.setZipCode(request.getZipCode());
        library.setPhone(request.getPhone());
        library.setEmail(request.getEmail());
        library.setDescription(request.getDescription());

        library = libraryRepository.save(library);

        auditService.logAction("LIBRARY_UPDATED", performedBy,
                "Library updated: " + library.getName(), "LIBRARY", library.getId());

        logger.info("Library updated: {}", library.getName());

        return mapToResponse(library);
    }

    @Transactional
    @CacheEvict(value = "libraries", allEntries = true)
    public void deleteLibrary(Long id, String performedBy) {
        Library library = libraryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Library not found with id: " + id));

        if (!library.getBooks().isEmpty()) {
            throw new RuntimeException("Cannot delete library with existing books. Please remove all books first.");
        }

        libraryRepository.delete(library);

        auditService.logAction("LIBRARY_DELETED", performedBy,
                "Library deleted: " + library.getName(), "LIBRARY", id);

        logger.info("Library deleted: {}", library.getName());
    }

    public Library getLibraryEntity(Long id) {
        return libraryRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Library not found with id: " + id));
    }

    private LibraryResponse mapToResponse(Library library) {
        return new LibraryResponse(
                library.getId(),
                library.getName(),
                library.getAddress(),
                library.getCity(),
                library.getState(),
                library.getZipCode(),
                library.getPhone(),
                library.getEmail(),
                library.getDescription(),
                library.getBooks() != null ? library.getBooks().size() : 0,
                library.getCreatedAt(),
                library.getUpdatedAt()
        );
    }
}

