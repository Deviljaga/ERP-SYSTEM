package com.jagannath.studentmanagementsystem.subject;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record SubReqDto(

        @NotBlank(message = "Subject code is required")
        String subjectCode,

        @NotBlank(message = "Subject name is required")
        String subjectName,

        @NotNull(message = "Department ID is required")
        Long departmentId,

        @NotNull(message = "Semester ID is required")
        Long semesterId
) {

}
