package com.jagannath.studentmanagementsystem.security;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record RegisterRequestDto(
        @NotBlank String regdno, @NotBlank
@Email String email, @NotBlank String username, @NotBlank
@Size(min = 8, message = "Password must contain at least 8 characters")String password
) {
}
