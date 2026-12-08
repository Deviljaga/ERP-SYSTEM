package com.jagannath.studentmanagementsystem.students;

import com.jagannath.studentmanagementsystem.enums.Gender;
import com.jagannath.studentmanagementsystem.enums.Role;

import java.time.LocalDate;

public record StudentResDto(
         Long id,
         String regdno,
         String name,
         String email,
         String phone,
         String address,
         Gender gender,
         LocalDate dob,
         String departmentName,
         String programName,
         Role role
) {

    public static StudentResDto from(Student student){
        return new StudentResDto(
                student.getId(),
                student.getRegdno(),
                student.getName(),
                student.getEmail(),
                student.getPhone(),
                student.getAddress(),
                student.getGender(),
                student.getDob(),
                student.getDepartment().getDepartmentName(),
                student.getProgram().getProgramName(),
                student.getRole()

        );
    }
}
