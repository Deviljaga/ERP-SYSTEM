package com.jagannath.studentmanagementsystem.subject;

public record SubResDto(
        Long id,
        String subjectCode,
        String subjectName,
        String departmentName,
        String semesterName

) {
    public static SubResDto from(Subject subject){
        return new SubResDto(
                subject.getId(),
                subject.getSubjectCode(),
                subject.getSubjectName(),
                subject.getDepartment().getDepartmentName(),
                subject.getSemester().getSemesterName()
        );
    }

}
