package com.trinh.novelshop.dto.response;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfileResponse {

    private Long id;

    private String email;

    private String fullName;

    private LocalDateTime createdAt;
}
