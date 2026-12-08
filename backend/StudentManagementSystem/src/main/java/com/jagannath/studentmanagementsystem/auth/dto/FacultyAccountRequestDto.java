package com.jagannath.studentmanagementsystem.auth.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record FacultyAccountRequestDto(
        @NotBlank
        String empCode, @NotBlank @Email String email, @NotBlank String username,@NotBlank @Size(min = 8) String password
) {
}
