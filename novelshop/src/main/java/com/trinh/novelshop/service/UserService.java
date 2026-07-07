package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.response.UserProfileResponse;

public interface UserService {

    UserProfileResponse getCurrentUser(Long userId);
}
