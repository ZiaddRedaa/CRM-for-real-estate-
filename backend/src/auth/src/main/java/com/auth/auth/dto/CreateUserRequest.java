package com.auth.auth.dto;

import com.auth.auth.entity.Role;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateUserRequest(
    @NotBlank @Size(min = 3, max = 100) String name,
    @NotBlank @Email @Size(max = 254) String email,
    @NotBlank @Pattern(regexp = "^01[0125][0-9]{8}$") String phone,
    @NotBlank @Size(min = 8, max = 72) String password,
    @NotNull Role role
) {}
