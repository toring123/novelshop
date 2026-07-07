package com.trinh.novelshop.service.impl;

import com.trinh.novelshop.dto.request.LoginRequest;
import com.trinh.novelshop.dto.request.RegisterRequest;
import com.trinh.novelshop.dto.response.JwtAuthResponse;
import com.trinh.novelshop.dto.response.MessageResponse;
import com.trinh.novelshop.exception.DuplicateResourceException;
import com.trinh.novelshop.exception.ResourceNotFoundException;
import com.trinh.novelshop.model.security.Role;
import com.trinh.novelshop.model.security.RoleName;
import com.trinh.novelshop.model.security.User;
import com.trinh.novelshop.repository.RoleRepository;
import com.trinh.novelshop.repository.UserRepository;
import com.trinh.novelshop.security.JwtTokenProvider;
import com.trinh.novelshop.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RoleRepository roleRepository;
    private final PasswordEncoder passwordEncoder;
    private final AuthenticationManager authenticationManager;
    private final JwtTokenProvider jwtTokenProvider;

    @Override
    @Transactional
    public MessageResponse register(RegisterRequest request) {
        if (userRepository.existsByEmail(request.getEmail())) {
            throw new DuplicateResourceException("User", "email", request.getEmail());
        }

        Role userRole = roleRepository.findByName(RoleName.ROLE_USER)
                .orElseThrow(() -> new ResourceNotFoundException("Role", "name", RoleName.ROLE_USER));

        User user = User.builder()
                .email(request.getEmail())
                .password(passwordEncoder.encode(request.getPassword()))
                .fullName(request.getFullName())
                .roles(List.of(userRole))
                .build();

        userRepository.save(user);

        return MessageResponse.builder()
                .message("User registered successfully")
                .build();
    }

    @Override
    public JwtAuthResponse login(LoginRequest request) {
        Authentication authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getEmail(), request.getPassword())
        );

        String accessToken = jwtTokenProvider.generateAccessToken(authentication);
        String refreshToken = jwtTokenProvider.generateRefreshToken(authentication);

        return JwtAuthResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
