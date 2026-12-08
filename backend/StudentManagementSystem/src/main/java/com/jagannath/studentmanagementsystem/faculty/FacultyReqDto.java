package com.jagannath.studentmanagementsystem.faculty;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record FacultyReqDto(
        String name,
        @NotBlank(message = "Phone number is required")
        @Pattern(
                regexp = "^[0-9]{10,12}$",
                message = "Phone number must contain 10 to 12 digits"
        )
        String phone,
        String email,
        Long departmentId
) {
}
