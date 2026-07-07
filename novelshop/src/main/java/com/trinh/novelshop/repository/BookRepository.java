package com.trinh.novelshop.repository;

import com.trinh.novelshop.model.catalog.Book;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

@Repository
public interface BookRepository extends JpaRepository<Book, Long> {

    /**
     * Paginated book listing with optional category filter and title/ISBN search.
     * Excludes soft-deleted books.
     */
    @Query("SELECT DISTINCT b FROM Book b " +
           "LEFT JOIN b.categories c " +
           "WHERE b.isDeleted = false " +
           "AND (:categoryId IS NULL OR c.id = :categoryId) " +
           "AND (:search IS NULL OR LOWER(b.title) LIKE LOWER(CONCAT('%', :search, '%')) " +
           "     OR LOWER(b.isbn) LIKE LOWER(CONCAT('%', :search, '%')))")
    Page<Book> findBooks(@Param("categoryId") Long categoryId,
                         @Param("search") String search,
                         Pageable pageable);

    boolean existsByIsbn(String isbn);
}
