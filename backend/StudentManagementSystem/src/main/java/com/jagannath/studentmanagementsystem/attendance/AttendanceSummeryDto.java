package com.jagannath.studentmanagementsystem.attendance;

public record AttendanceSummeryDto(
        String subjectName,
        Long totalClasses,
        Long present,
        Long absent,
        Double percentage
) {
}
