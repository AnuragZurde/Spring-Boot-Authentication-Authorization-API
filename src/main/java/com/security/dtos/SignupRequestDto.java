package com.security.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class SignupRequestDto {

    @NotBlank(message = "Username is Required.")
    private String username;

    @NotBlank(message = "Password is Required.")
    private String password;

    @Email
    @NotBlank(message = "Email is required.")
    private String email;
}
