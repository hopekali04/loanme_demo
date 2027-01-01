package com.fintech.loanportal.dto;

import com.fintech.loanportal.entity.RoleName;
import com.fintech.loanportal.entity.User;
import com.fintech.loanportal.entity.UserStatus;
import java.time.Instant;

public record UserResponse(
        Long id,
        String firstName,
        String lastName,
        String email,
        String phoneNumber,
        UserStatus status,
        boolean admin,
        Instant lastLoginAt,
        Instant createdAt) {

    public static UserResponse from(User user) {
        return new UserResponse(
                user.getId(),
                user.getFirstName(),
                user.getLastName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getStatus(),
                user.getRoles().stream().anyMatch(role -> role.getName() == RoleName.ROLE_ADMIN),
                user.getLastLoginAt(),
                user.getCreatedAt());
    }
}
