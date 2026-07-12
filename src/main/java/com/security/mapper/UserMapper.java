package com.security.mapper;

import com.security.dtos.LoginResponseDto;
import com.security.dtos.SignupResponseDto;
import com.security.dtos.UserProfileResponseDto;
import com.security.entites.User;
import com.security.entites.UserRole;
import org.mapstruct.Mapper;

import java.util.Set;
import java.util.stream.Collectors;

@Mapper(componentModel = "spring")
public interface UserMapper {

    LoginResponseDto toLoginResponseDto(User user);

    SignupResponseDto toSignResponseDto(User user);

    UserProfileResponseDto toUserProfileResponseDto(User user);

    default Set<String> mapRoles(Set<UserRole> roles){
        if (roles == null){
            return null;
        }
        return roles.stream()
                .map(userRole -> userRole.getRole().name())
                .collect(Collectors.toSet());
    }
}
