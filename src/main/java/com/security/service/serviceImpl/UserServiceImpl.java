package com.security.service.serviceImpl;

import com.security.dtos.UserProfileResponseDto;
import com.security.dtos.UserUpdateRequestDto;
import com.security.entites.User;
import com.security.mapper.UserMapper;
import com.security.repository.RefreshTokenRepository;
import com.security.repository.UserRepository;
import com.security.service.UserService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class UserServiceImpl implements UserService {

    private final UserRepository userRepository;
    private final RefreshTokenRepository refreshTokenRepository;
    private final PasswordEncoder passwordEncoder;
    private final UserMapper userMapper;

    @Override
    public UserProfileResponseDto getMyProfile (User currentUser) {
        return userMapper.toUserProfileResponseDto(currentUser);
    }

    @Override
    @Transactional
    public UserProfileResponseDto updateMyProfile (User currentUser, UserUpdateRequestDto request) {
        currentUser.setEmail(request.getEmail());

        if (request.getNewPassword() != null && !request.getNewPassword().isBlank()){
            currentUser.setPassword(passwordEncoder.encode(request.getNewPassword()));
        }

        User updateUser = userRepository.save(currentUser);

        return userMapper.toUserProfileResponseDto(updateUser);
    }

    @Override
    @Transactional
    public void deleteMyAccount (User currentUser) {
        refreshTokenRepository.deleteByUser(currentUser);

        userRepository.delete(currentUser);
    }
}
