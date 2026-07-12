package com.security.controller;

import com.security.dtos.UserProfileResponseDto;
import com.security.dtos.UserUpdateRequestDto;
import com.security.entites.User;
import com.security.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/users")
public class UserController {

    private final UserService userService;

    @GetMapping("/me")
    public ResponseEntity<UserProfileResponseDto> getMyProfile(@AuthenticationPrincipal User currentUser){
        return ResponseEntity.ok(userService.getMyProfile(currentUser));
    }

    @PutMapping("/update")
    public ResponseEntity<UserProfileResponseDto> updateMyProfile(@AuthenticationPrincipal User currentUser,
                                                                  @Valid @RequestBody UserUpdateRequestDto request){
        return ResponseEntity.ok(userService.updateMyProfile(currentUser, request));
    }

    @DeleteMapping("/delete")
    public ResponseEntity<String > deleteMyAccount(@AuthenticationPrincipal User currentUser){
        userService.deleteMyAccount(currentUser);
        return ResponseEntity.ok("Account has been permanently deleted successfully.");
    }
}
