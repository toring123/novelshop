package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.response.UserProfileResponse;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.mapper.UserMapper;
import com.trinh.novelshop.model.security.User;
import com.trinh.novelshop.repository.UserRepository;
import com.trinh.novelshop.service.UserService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;

    @Override
    @Transactional(readOnly = true)
    public UserProfileResponse getCurrentUser(Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User", "id", userId));
        return userMapper.toUserProfileResponse(user);
    }
}
