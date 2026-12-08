package com.jagannath.studentmanagementsystem.attendance;

import com.jagannath.studentmanagementsystem.enums.AttendanceStatus;

import java.time.LocalDate;

public record AttendanceResponseDto(
        Long id,
        String studentName,
        String subjectName,
        LocalDate attendanceDate,
        AttendanceStatus status
) {
    public static AttendanceResponseDto from(Attendance attendance) {
        return new AttendanceResponseDto(
                attendance.getId(),
                attendance.getStudent().getName(),
                attendance.getSubject().getSubjectName(),
                attendance.getAttendanceDate(),
                attendance.getStatus()
        );
    }
}
