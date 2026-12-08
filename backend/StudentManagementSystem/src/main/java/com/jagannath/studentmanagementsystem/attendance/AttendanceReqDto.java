package com.jagannath.studentmanagementsystem.attendance;

import com.jagannath.studentmanagementsystem.enums.AttendanceStatus;

import java.time.LocalDate;

public record AttendanceReqDto(
        Long studentId,
        Long subjectId,
        LocalDate attendanceDate,
        AttendanceStatus status
) {}
