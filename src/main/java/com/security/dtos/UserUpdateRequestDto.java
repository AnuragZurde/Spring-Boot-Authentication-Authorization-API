package com.security.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class UserUpdateRequestDto {

    @Email
    @NotBlank(message = "Email cannot be blank.")
    private String email;

    private String newPassword;
}
