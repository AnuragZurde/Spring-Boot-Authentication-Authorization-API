package com.security.service;

import com.security.dtos.UserProfileResponseDto;
import com.security.dtos.UserUpdateRequestDto;
import com.security.entites.User;

public interface UserService {

    UserProfileResponseDto getMyProfile(User currentUser);

    UserProfileResponseDto updateMyProfile(User currentUser, UserUpdateRequestDto request);

    void deleteMyAccount(User currentUser);
}
