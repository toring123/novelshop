package com.trinh.novelshop.dto.response;

import lombok.*;

import java.math.BigDecimal;
import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BookResponse {

    private Long id;

    private String title;

    private BigDecimal price;

    private String coverImage;

    private List<String> authorNames;
}
