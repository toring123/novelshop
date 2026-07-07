package com.trinh.novelshop.mapper;

import com.trinh.novelshop.dto.response.BookDetailResponse;
import com.trinh.novelshop.dto.response.BookResponse;
import com.trinh.novelshop.model.catalog.Author;
import com.trinh.novelshop.model.catalog.Book;
import com.trinh.novelshop.model.catalog.Category;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.Named;

import java.util.List;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface BookMapper {

        @Mapping(target = "authorNames", source = "authors", qualifiedByName = "authorsToNames")
        BookResponse toBookResponse(Book book);

        @Mapping(target = "categoryNames", source = "categories", qualifiedByName = "categoriesToNames")
        @Mapping(target = "authorNames", source = "authors", qualifiedByName = "authorsToNames")
        BookDetailResponse toBookDetailResponse(Book book);

        @Named("authorsToNames")
        default List<String> authorsToNames(List<Author> authors) {
                if (authors == null)
                        return null;
                return authors.stream()
                                .map(Author::getFullName)
                                .collect(Collectors.toList());
        }

        @Named("categoriesToNames")
        default List<String> categoriesToNames(List<Category> categories) {
                if (categories == null)
                        return null;
                return categories.stream()
                                .map(Category::getName)
                                .collect(Collectors.toList());
        }
}
