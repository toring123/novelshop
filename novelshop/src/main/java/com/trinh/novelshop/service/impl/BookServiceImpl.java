package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.request.CreateBookRequest;
import com.trinh.novelshop.dto.request.UpdateBookRequest;
import com.trinh.novelshop.dto.response.BookDetailResponse;
import com.trinh.novelshop.dto.response.BookResponse;
import com.trinh.novelshop.dto.response.PageResponse;
import com.trinh.novelshop.exception.DuplicateResourceException;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.mapper.BookMapper;
import com.trinh.novelshop.model.catalog.Author;
import com.trinh.novelshop.model.catalog.Book;
import com.trinh.novelshop.model.catalog.Category;
import com.trinh.novelshop.repository.AuthorRepository;
import com.trinh.novelshop.repository.BookRepository;
import com.trinh.novelshop.repository.CategoryRepository;
import com.trinh.novelshop.service.BookService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class BookServiceImpl implements BookService {

    private final BookRepository bookRepository;
    private final AuthorRepository authorRepository;
    private final CategoryRepository categoryRepository;
    private final BookMapper bookMapper;

    @Override
    @Transactional(readOnly = true)
    public PageResponse<BookResponse> getBooks(int page, int size, Long categoryId, String search) {
        Pageable pageable = PageRequest.of(page, size, Sort.by("createdAt").descending());
        Page<Book> bookPage = bookRepository.findBooks(categoryId, search, pageable);

        List<BookResponse> content = bookPage.getContent().stream()
                .map(bookMapper::toBookResponse)
                .toList();

        return PageResponse.<BookResponse>builder()
                .content(content)
                .pageNumber(bookPage.getNumber())
                .pageSize(bookPage.getSize())
                .totalElements(bookPage.getTotalElements())
                .totalPages(bookPage.getTotalPages())
                .last(bookPage.isLast())
                .build();
    }

    @Override
    @Transactional(readOnly = true)
    public BookDetailResponse getBookById(Long id) {
        Book book = bookRepository.findById(id)
                .filter(b -> !b.getIsDeleted())
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));
        return bookMapper.toBookDetailResponse(book);
    }

    @Override
    @Transactional
    public BookDetailResponse createBook(CreateBookRequest request) {
        if (bookRepository.existsByIsbn(request.getIsbn())) {
            throw new DuplicateResourceException("Book", "isbn", request.getIsbn());
        }

        List<Category> categories = categoryRepository.findAllById(request.getCategoryIds());
        List<Author> authors = authorRepository.findAllById(request.getAuthorIds());

        Book book = Book.builder()
                .title(request.getTitle())
                .isbn(request.getIsbn())
                .price(request.getPrice())
                .stockQuantity(request.getStockQuantity())
                .coverImage(request.getCoverImage())
                .categories(categories)
                .authors(authors)
                .build();

        Book saved = bookRepository.save(book);
        return bookMapper.toBookDetailResponse(saved);
    }

    @Override
    @Transactional
    public BookDetailResponse updateBook(Long id, UpdateBookRequest request) {
        Book book = bookRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Book", "id", id));

        // Partial update — only set non-null fields
        if (request.getTitle() != null) book.setTitle(request.getTitle());
        if (request.getIsbn() != null) {
            if (!request.getIsbn().equals(book.getIsbn()) && bookRepository.existsByIsbn(request.getIsbn())) {
                throw new DuplicateResourceException("Book", "isbn", request.getIsbn());
            }
            book.setIsbn(request.getIsbn());
        }
        if (request.getPrice() != null) book.setPrice(request.getPrice());
        if (request.getStockQuantity() != null) book.setStockQuantity(request.getStockQuantity());
        if (request.getCoverImage() != null) book.setCoverImage(request.getCoverImage());
        if (request.getCategoryIds() != null) {
            book.setCategories(categoryRepository.findAllById(request.getCategoryIds()));
        }
        if (request.getAuthorIds() != null) {
            book.setAuthors(authorRepository.findAllById(request.getAuthorIds()));
        }

        Book saved = bookRepository.save(book);
        return bookMapper.toBookDetailResponse(saved);
    }
}
