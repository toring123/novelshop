package com.trinh.novelshop.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StatusHistoryResponse {

    private String oldStatus;

    private String newStatus;

    private String note;

    private LocalDateTime createdAt;
}
