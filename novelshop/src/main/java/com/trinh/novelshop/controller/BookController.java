package com.trinh.novelshop.controller;

import com.trinh.novelshop.dto.request.CreateBookRequest;
import com.trinh.novelshop.dto.request.UpdateBookRequest;
import com.trinh.novelshop.dto.response.BookDetailResponse;
import com.trinh.novelshop.dto.response.BookResponse;
import com.trinh.novelshop.dto.response.PageResponse;
import com.trinh.novelshop.service.BookService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
public class BookController {

    private final BookService bookService;

    /**
     * GET /api/v1/books
     * Browse books with pagination, optional category filter and search.
     */
    @GetMapping("/books")
    public ResponseEntity<PageResponse<BookResponse>> getBooks(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size,
            @RequestParam(required = false) Long categoryId,
            @RequestParam(required = false) String search
    ) {
        return ResponseEntity.ok(bookService.getBooks(page, size, categoryId, search));
    }

    /**
     * GET /api/v1/books/{id}
     * Get full details of a single book.
     */
    @GetMapping("/books/{id}")
    public ResponseEntity<BookDetailResponse> getBookById(@PathVariable Long id) {
        return ResponseEntity.ok(bookService.getBookById(id));
    }

    /**
     * POST /api/v1/admin/books
     * [ADMIN] Create a new book.
     */
    @PostMapping("/admin/books")
    public ResponseEntity<BookDetailResponse> createBook(@Valid @RequestBody CreateBookRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(bookService.createBook(request));
    }

    /**
     * PUT /api/v1/admin/books/{id}
     * [ADMIN] Update an existing book.
     */
    @PutMapping("/admin/books/{id}")
    public ResponseEntity<BookDetailResponse> updateBook(
            @PathVariable Long id,
            @Valid @RequestBody UpdateBookRequest request
    ) {
        return ResponseEntity.ok(bookService.updateBook(id, request));
    }
}
