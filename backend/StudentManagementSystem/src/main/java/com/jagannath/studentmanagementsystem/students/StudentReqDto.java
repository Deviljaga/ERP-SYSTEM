package com.jagannath.studentmanagementsystem.students;

import com.jagannath.studentmanagementsystem.enums.Gender;

import java.time.LocalDate;

public record StudentReqDto(
        String name,
        String email,
        String phone,
        LocalDate dob,
        String address,
        Gender gender,
        Long departmentId,
        Long programId
) {
}
