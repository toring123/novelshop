package com.trinh.novelshop.service;

import com.trinh.novelshop.dto.request.LoginRequest;
import com.trinh.novelshop.dto.request.RegisterRequest;
import com.trinh.novelshop.dto.response.JwtAuthResponse;
import com.trinh.novelshop.dto.response.MessageResponse;

public interface AuthService {

    MessageResponse register(RegisterRequest request);

    JwtAuthResponse login(LoginRequest request);
}
