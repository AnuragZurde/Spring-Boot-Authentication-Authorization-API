package com.security.service;

import com.security.dtos.*;
import jakarta.validation.Valid;
import org.jspecify.annotations.Nullable;

public interface AuthService {

    LoginResponseDto login (@Valid LoginRequestDto request);

    SignupResponseDto signup (SignupRequestDto request);

    RefreshTokenResponseDto refreshToken(@Valid RefreshTokenRequestDto request);
}
