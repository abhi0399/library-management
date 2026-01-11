package com.library.management.controller;

import com.library.management.dto.request.BookRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.BookResponse;
import com.library.management.security.JwtUtil;
import com.library.management.service.BookService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.security.Principal;
import java.util.List;

@RestController
@RequestMapping("/books")
@Tag(name = "Book Management", description = "Book management APIs")
@SecurityRequirement(name = "bearerAuth")
public class BookController {

    @Autowired
    private BookService bookService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Add Book", description = "Add a new book to the library")
    public ResponseEntity<ApiResponse<BookResponse>> addBook(
            @Valid @RequestBody BookRequest request,
            Principal principal) {
        String email = principal.getName();
        BookResponse response = bookService.addBook(request, email);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Book added successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Book by ID", description = "Get book details by ID")
    public ResponseEntity<ApiResponse<BookResponse>> getBookById(@PathVariable Long id) {
        BookResponse response = bookService.getBookById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Book retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get All Books", description = "Get paginated list of all books")
    public ResponseEntity<ApiResponse<List<BookResponse>>> getAllBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction sortDir) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<BookResponse> response = bookService.getAllBooks(pageable);
        return ResponseEntity.ok(ApiResponse.success(response.toList(), "Books retrieved successfully"));
    }

    @GetMapping("/search")
    @Operation(summary = "Search Books", description = "Search books by title, author, or category")
    public ResponseEntity<ApiResponse<List<BookResponse>>> searchBooks(
            @RequestParam String keyword) {
        List<BookResponse> response = bookService.searchBooks(keyword);
        return ResponseEntity.ok(ApiResponse.success(response, "Search completed successfully"));
    }

    @GetMapping("/category/{category}")
    @Operation(summary = "Get Books by Category", description = "Get all books in a specific category")
    public ResponseEntity<ApiResponse<List<BookResponse>>> getBooksByCategory(
            @PathVariable String category) {
        List<BookResponse> response = bookService.getBooksByCategory(category);
        return ResponseEntity.ok(ApiResponse.success(response, "Books retrieved successfully"));
    }

    @GetMapping("/library/{libraryId}")
    @Operation(summary = "Get Books by Library", description = "Get all books in a specific library")
    public ResponseEntity<ApiResponse<List<BookResponse>>> getBooksByLibraryId(
            @PathVariable Long libraryId) {
        List<BookResponse> response = bookService.getBooksByLibraryId(libraryId);
        return ResponseEntity.ok(ApiResponse.success(response, "Books retrieved successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Update Book", description = "Update book details")
    public ResponseEntity<ApiResponse<BookResponse>> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody BookRequest request,
            final Principal principal) {
        String email = principal.getName();
        BookResponse response = bookService.updateBook(id, request, email);
        return ResponseEntity.ok(ApiResponse.success(response, "Book updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Delete Book", description = "Delete a book from the library")
    public ResponseEntity<ApiResponse<Void>> deleteBook(
            @PathVariable Long id,
            final Principal principal) {
        String email = principal.getName();
        bookService.deleteBook(id, email);
        return ResponseEntity.ok(ApiResponse.success(null, "Book deleted successfully"));
    }
}
