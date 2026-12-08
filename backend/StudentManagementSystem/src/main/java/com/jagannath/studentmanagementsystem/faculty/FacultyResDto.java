package com.jagannath.studentmanagementsystem.faculty;

import com.jagannath.studentmanagementsystem.enums.Role;

public record FacultyResDto(
        Long id,
        String name,
        String email,
        String phone,
        String empCode,
        String departmentName,
        Role role
) {
    public static FacultyResDto from(Faculty faculty){
        return new FacultyResDto(
                faculty.getId(),
                faculty.getName(),
                faculty.getEmail(),
                faculty.getPhone(),
                faculty.getEmpCode(),
                faculty.getDepartment().getDepartmentName(),
                faculty.getRole()
        );
    }
}
