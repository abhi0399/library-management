package com.library.management.controller;

import com.library.management.dto.request.LibraryRequest;
import com.library.management.dto.response.ApiResponse;
import com.library.management.dto.response.LibraryResponse;
import com.library.management.security.JwtUtil;
import com.library.management.service.LibraryManagementService;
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
@RequestMapping("/libraries")
@Tag(name = "Library Management", description = "Library management APIs (Admin only)")
@SecurityRequirement(name = "bearerAuth")
public class LibraryManagementController {

    @Autowired
    private LibraryManagementService libraryManagementService;

    @Autowired
    private JwtUtil jwtUtil;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Create Library", description = "Create a new library (Admin only)")
    public ResponseEntity<ApiResponse<LibraryResponse>> createLibrary(
            @Valid @RequestBody LibraryRequest request,
            Principal principal) {
        String email = principal.getName();
        LibraryResponse response = libraryManagementService.createLibrary(request, email);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(response, "Library created successfully"));
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get Library by ID", description = "Get library details by ID")
    public ResponseEntity<ApiResponse<LibraryResponse>> getLibraryById(@PathVariable Long id) {
        LibraryResponse response = libraryManagementService.getLibraryById(id);
        return ResponseEntity.ok(ApiResponse.success(response, "Library retrieved successfully"));
    }

    @GetMapping
    @Operation(summary = "Get All Libraries", description = "Get paginated list of all libraries")
    public ResponseEntity<ApiResponse<Page<LibraryResponse>>> getAllLibraries(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(defaultValue = "id") String sortBy,
            @RequestParam(defaultValue = "ASC") Sort.Direction sortDir) {
        Pageable pageable = PageRequest.of(page, size, Sort.by(sortDir, sortBy));
        Page<LibraryResponse> response = libraryManagementService.getAllLibraries(pageable);
        return ResponseEntity.ok(ApiResponse.success(response, "Libraries retrieved successfully"));
    }

    @GetMapping("/all")
    @Operation(summary = "Get All Libraries (List)", description = "Get list of all libraries without pagination")
    public ResponseEntity<ApiResponse<List<LibraryResponse>>> getAllLibrariesList() {
        List<LibraryResponse> response = libraryManagementService.getAllLibraries();
        return ResponseEntity.ok(ApiResponse.success(response, "Libraries retrieved successfully"));
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Update Library", description = "Update library details (Admin only)")
    public ResponseEntity<ApiResponse<LibraryResponse>> updateLibrary(
            @PathVariable Long id,
            @Valid @RequestBody LibraryRequest request,
            Principal principal) {
        String email = principal.getName();
        LibraryResponse response = libraryManagementService.updateLibrary(id, request, email);
        return ResponseEntity.ok(ApiResponse.success(response, "Library updated successfully"));
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Delete Library", description = "Delete a library (Admin only). Cannot delete if books exist.")
    public ResponseEntity<ApiResponse<Void>> deleteLibrary(
            @PathVariable Long id,
            Principal principal) {
        String email = principal.getName();
        libraryManagementService.deleteLibrary(id, email);
        return ResponseEntity.ok(ApiResponse.success(null, "Library deleted successfully"));
    }
}

