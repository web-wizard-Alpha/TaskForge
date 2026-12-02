package com.TaskForge.Project.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Size;

public record UpdateUserRequest(

        @Size(min = 3, max = 30,
                message = "Username must be between 3 and 30 characters")
        String username,

        @Email(message = "Please provide a valid email address")
        String email,

        @Size(max = 100,
                message = "Full name cannot exceed 100 characters")
        String fullName

) {}
