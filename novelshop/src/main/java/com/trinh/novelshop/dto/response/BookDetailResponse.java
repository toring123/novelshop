package com.trinh.novelshop.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookDetailResponse {

    private Long id;

    private String title;

    private String isbn;

    private BigDecimal price;

    private Integer stockQuantity;

    private String coverImage;

    private Boolean isDeleted;

    private LocalDateTime createdAt;

    private LocalDateTime updatedAt;

    private List<String> categoryNames;

    private List<String> authorNames;
}
