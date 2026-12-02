package com.TaskForge.Project.dto;

import com.TaskForge.Project.Entity.Role;

import java.time.LocalDateTime;

public record UserResponse(
        Long id,
        String username,
        String email,
        String fullname,
        Role role,
        LocalDateTime createdAt
) {
}
