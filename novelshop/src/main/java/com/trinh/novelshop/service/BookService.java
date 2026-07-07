package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.request.CreateBookRequest;
import com.trinh.novelshop.dto.request.UpdateBookRequest;
import com.trinh.novelshop.dto.response.BookDetailResponse;
import com.trinh.novelshop.dto.response.BookResponse;
import com.trinh.novelshop.dto.response.PageResponse;

public interface BookService {

    PageResponse<BookResponse> getBooks(int page, int size, Long categoryId, String search);

    BookDetailResponse getBookById(Long id);

    BookDetailResponse createBook(CreateBookRequest request);

    BookDetailResponse updateBook(Long id, UpdateBookRequest request);
}
