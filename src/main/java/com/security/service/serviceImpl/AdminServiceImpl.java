package com.security.service.serviceImpl;

import com.security.entites.User;
import com.security.entites.UserRole;
import com.security.enums.Role;
import com.security.error.ResourceNotFoundException;
import com.security.repository.UserRepository;
import com.security.service.AdminService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;

    @Override
    @Transactional
    public void promoteToAdmin (Long userId) {
        User user = userRepository.findById(userId)
                .orElseThrow(()-> new ResourceNotFoundException("User Not Found With id " + userId));

        boolean alreadyAdmin = user.getRoles().stream()
                .anyMatch(userRole -> userRole.getRole() == Role.ADMIN);

        if (alreadyAdmin){
            return;
        }

        UserRole adminRole = UserRole.builder()
                .role(Role.ADMIN)
                .user(user)
                .build();

        user.getRoles().add(adminRole);
        userRepository.save(user);
    }
}
