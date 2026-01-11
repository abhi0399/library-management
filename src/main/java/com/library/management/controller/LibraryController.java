package com.library.management.controller;

import com.library.management.dto.request.IssueBookRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.LibraryTransactionResponse;
import com.library.management.security.JwtUtil;
import com.library.management.service.LibraryService;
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

import java.util.List;

@RestController
@RequestMapping("/library")
@Tag(name = "Library Transactions", description = "Library transaction management APIs")
@SecurityRequirement(name = "bearerAuth")
public class LibraryController {

    @Autowired
    private LibraryService libraryService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping("/issue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Issue Book", description = "Issue a book to a user")
    public ResponseEntity<ApiResponse<LibraryTransactionResponse>> issueBook(
            @Valid @RequestBody IssueBookRequest request,
            @RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token.substring(7));
        LibraryTransactionResponse response = libraryService.issueBook(request, email);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Book issued successfully"));
    }

    @PostMapping("/return/{transactionId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Return Book", description = "Return a book")
    public ResponseEntity<ApiResponse<LibraryTransactionResponse>> returnBook(
            @PathVariable Long transactionId,
            @RequestHeader("Authorization") String token) {
        String email = jwtUtil.extractUsername(token.substring(7));
        LibraryTransactionResponse response = libraryService.returnBook(transactionId, email);
        return ResponseEntity.ok(ApiResponse.success(response, "Book returned successfully"));
    }

    @GetMapping("/transactions/{id}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get Transaction by ID", description = "Get transaction details by ID")
    public ResponseEntity<ApiResponse<LibraryTransactionResponse>> getTransactionById(@PathVariable Long id) {
        LibraryTransactionResponse response = libraryService.getTransactionById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Transaction retrieved successfully"));
    }

    @GetMapping("/transactions/user/{userId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get Transactions by User", description = "Get all transactions for a user")
    public ResponseEntity<ApiResponse<List<LibraryTransactionResponse>>> getTransactionsByUserId(
            @PathVariable Long userId) {
        List<LibraryTransactionResponse> response = libraryService.getTransactionsByUserId(userId);
        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully"));
    }

    @GetMapping("/transactions/book/{bookId}")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get Transactions by Book", description = "Get all transactions for a book")
    public ResponseEntity<ApiResponse<List<LibraryTransactionResponse>>> getTransactionsByBookId(
            @PathVariable Long bookId) {
        List<LibraryTransactionResponse> response = libraryService.getTransactionsByBookId(bookId);
        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully"));
    }

    @GetMapping("/transactions")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get All Transactions", description = "Get paginated list of all transactions")
    public ResponseEntity<ApiResponse<Page<LibraryTransactionResponse>>> getAllTransactions(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "DESC") Sort.Direction sortDir) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<LibraryTransactionResponse> response = libraryService.getAllTransactions(pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Transactions retrieved successfully"));
    }

    @GetMapping("/transactions/overdue")
    @PreAuthorize("hasAnyRole('ADMIN', 'LIBRARIAN')")
    @Operation(summary = "Get Overdue Transactions", description = "Get all overdue book transactions")
    public ResponseEntity<ApiResponse<List<LibraryTransactionResponse>>> getOverdueTransactions() {
        List<LibraryTransactionResponse> response = libraryService.getOverdueTransactions();
        return ResponseEntity.ok(ApiResponse.success(response, "Overdue transactions retrieved successfully"));
    }
}
