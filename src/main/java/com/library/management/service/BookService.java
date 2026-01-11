package com.library.management.service;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.BookResponse;
import com.library.management.entity.Book;
import com.library.management.repository.BookRepository;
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
public class BookService {

    private static final Logger logger = LoggerFactory.getLogger(BookService.class);

    @Autowired
    private BookRepository bookRepository;

    @Autowired
    private AuditService auditService;

    @Autowired
    private LibraryManagementService libraryManagementService;

    @Transactional
    @CacheEvict(value = {"books", "bookSearch"}, allEntries = true)
    public BookResponse addBook(BookRequest request, String performedBy) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new RuntimeException("Book with ISBN already exists: " + request.getIsbn());
        }

        // Validate and get library
        var library = libraryManagementService.getLibraryEntity(request.getLibraryId());

        Book book = new Book();
        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategory(request.getCategory());
        book.setIsbn(request.getIsbn());
        book.setLibrary(library);
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(request.getTotalCopies());

        book = bookRepository.save(book);

        auditService.logAction("BOOK_ADDED", performedBy, 
                "Book added: " + book.getTitle() + " to library: " + library.getName(), "BOOK", book.getId());

        logger.info("Book added: {} to library: {}", book.getTitle(), library.getName());

        return mapToResponse(book);
    }

    @Cacheable(value = "books", key = "#id")
    public BookResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));
        return mapToResponse(book);
    }

    public Page<BookResponse> getAllBooks(Pageable pageable) {
        return bookRepository.findAll(pageable).map(this::mapToResponse);
    }

    @Cacheable(value = "bookSearch", key = "#keyword")
    public List<BookResponse> searchBooks(String keyword) {
        List<Book> books = bookRepository.searchBooks(keyword);
        logger.info("Search performed for keyword: {}, found {} books", keyword, books.size());
        return books.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<BookResponse> getBooksByCategory(String category) {
        List<Book> books = bookRepository.findByCategory(category);
        return books.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    public List<BookResponse> getBooksByLibraryId(Long libraryId) {
        // Validate library exists
        libraryManagementService.getLibraryById(libraryId);
        
        List<Book> books = bookRepository.findByLibraryId(libraryId);
        return books.stream().map(this::mapToResponse).collect(Collectors.toList());
    }

    @Transactional
    @CacheEvict(value = {"books", "bookSearch"}, allEntries = true)
    public BookResponse updateBook(Long id, BookRequest request, String performedBy) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        if (!book.getIsbn().equals(request.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
            throw new RuntimeException("Book with ISBN already exists: " + request.getIsbn());
        }

        // Validate and get library
        var library = libraryManagementService.getLibraryEntity(request.getLibraryId());

        int oldTotalCopies = book.getTotalCopies();
        int oldAvailableCopies = book.getAvailableCopies();
        int difference = request.getTotalCopies() - oldTotalCopies;

        book.setTitle(request.getTitle());
        book.setAuthor(request.getAuthor());
        book.setCategory(request.getCategory());
        book.setIsbn(request.getIsbn());
        book.setLibrary(library);
        book.setTotalCopies(request.getTotalCopies());
        book.setAvailableCopies(oldAvailableCopies + difference);

        if (book.getAvailableCopies() < 0) {
            throw new RuntimeException("Available copies cannot be negative");
        }

        book = bookRepository.save(book);

        auditService.logAction("BOOK_UPDATED", performedBy, 
                "Book updated: " + book.getTitle() + " in library: " + library.getName(), "BOOK", book.getId());

        logger.info("Book updated: {} in library: {}", book.getTitle(), library.getName());

        return mapToResponse(book);
    }

    @Transactional
    @CacheEvict(value = {"books", "bookSearch"}, allEntries = true)
    public void deleteBook(Long id, String performedBy) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + id));

        bookRepository.delete(book);

        auditService.logAction("BOOK_DELETED", performedBy, 
                "Book deleted: " + book.getTitle(), "BOOK", id);

        logger.info("Book deleted: {}", book.getTitle());
    }

    public boolean isBookAvailable(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        return book.getAvailableCopies() > 0;
    }

    @Transactional
    public void decreaseAvailableCopies(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        if (book.getAvailableCopies() > 0) {
            book.setAvailableCopies(book.getAvailableCopies() - 1);
            bookRepository.save(book);
        }
    }

    @Transactional
    public void increaseAvailableCopies(Long bookId) {
        Book book = bookRepository.findById(bookId)
                .orElseThrow(() -> new RuntimeException("Book not found with id: " + bookId));
        if (book.getAvailableCopies() < book.getTotalCopies()) {
            book.setAvailableCopies(book.getAvailableCopies() + 1);
            bookRepository.save(book);
        }
    }

    private BookResponse mapToResponse(Book book) {
        return new BookResponse(
                book.getId(),
                book.getTitle(),
                book.getAuthor(),
                book.getCategory(),
                book.getIsbn(),
                book.getLibrary() != null ? book.getLibrary().getId() : null,
                book.getLibrary() != null ? book.getLibrary().getName() : null,
                book.getTotalCopies(),
                book.getAvailableCopies(),
                book.getCreatedAt(),
                book.getUpdatedAt()
        );
    }
}
