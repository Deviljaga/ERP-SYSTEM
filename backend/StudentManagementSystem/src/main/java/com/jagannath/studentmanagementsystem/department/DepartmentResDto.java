package com.jagannath.studentmanagementsystem.department;

public record DepartmentResDto(
        Long id,
        String departmentCode,
        String departmentName,
        String programName
) {
    public static DepartmentResDto from(Department department){
        return new DepartmentResDto(
                department.getId(),
                department.getDepartmentCode(),
                department.getDepartmentName(),
                department.getProgram().getProgramName()
        );
    }
}
