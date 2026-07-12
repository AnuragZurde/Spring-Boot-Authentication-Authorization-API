package com.security.service.serviceImpl;


import com.security.dtos.*;
import com.security.entites.RefreshToken;
import com.security.entites.User;
import com.security.entites.UserRole;
import com.security.enums.Role;
import com.security.mapper.UserMapper;
import com.security.repository.RefreshTokenRepository;
import com.security.repository.UserRepository;
import com.security.repository.UserRoleRepository;
import com.security.security.JwtUtil;
import com.security.service.AuthService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Set;


@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtil jwtUtil;
    private final AuthenticationManager authenticationManager;
    private final UserMapper userMapper;

    @Transactional
    @Override
    public LoginResponseDto login (LoginRequestDto request) {
        Authentication  authentication = authenticationManager.authenticate(
                new UsernamePasswordAuthenticationToken(request.getUsername(), request.getPassword())
        );

        User user = (User) authentication.getPrincipal();

        String jwtToken = jwtUtil.generateAccessToken(user);
        String refreshTokenString = jwtUtil.generateRefreshToken(user);

        refreshTokenRepository.deleteByUser(user);

        RefreshToken refreshToken = RefreshToken.builder()
                .token(refreshTokenString)
                .user(user)
                .expiryDate(Instant.now().plus(7, ChronoUnit.DAYS))
                .build();
        refreshTokenRepository.save(refreshToken);

        return new LoginResponseDto(user.getId(), user.getUsername(), jwtToken, refreshTokenString);
    }

    @Override
    public SignupResponseDto signup (SignupRequestDto request) {
        if (userRepository.existsByUsername(request.getUsername())){
            throw new IllegalArgumentException("User Already Present.");
        }

        User user = User.builder()
                .username(request.getUsername())
                .password(passwordEncoder.encode(request.getPassword()))
                .email(request.getEmail())
                .build();

        UserRole defaultRole = UserRole.builder()
                .role(Role.USER)
                .user(user)
                .build();

        user.setRoles(Set.of(defaultRole));

        User savedUser = userRepository.save(user);

        return userMapper.toSignResponseDto(savedUser);
    }

    @Override
    public RefreshTokenResponseDto refreshToken (RefreshTokenRequestDto request) {
        return refreshTokenRepository.findByToken(request.getRefreshToken())
                .map(token -> {
                    if (token.getExpiryDate().compareTo(Instant.now())<0){
                        refreshTokenRepository.delete(token);
                        throw new RuntimeException("Refresh Token has expired. Please log in again.");
                    }
                    return token;
                })
                .map(RefreshToken::getUser)
                .map(user -> {
                    String newAccessToken = jwtUtil.generateAccessToken(user);

                    return new RefreshTokenResponseDto(newAccessToken, request.getRefreshToken());
                })
                .orElseThrow(()-> new RuntimeException("Refresh token is not found in the database."));
    }
}