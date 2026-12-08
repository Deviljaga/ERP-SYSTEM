package com.jagannath.studentmanagementsystem.semester;

public record SemResDto(
        Long id,
        String semesterName,
        Integer semesterNum,
        String programName
){
    public static SemResDto from(Semester semester){
        return new SemResDto(
                semester.getId(),
                semester.getSemesterName(),
                semester.getSemesterNum(),
                semester.getProgram().getProgramName()
        );
    }
}

