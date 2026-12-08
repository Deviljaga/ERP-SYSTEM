package com.jagannath.studentmanagementsystem.attendance;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/student/attendance")
public class StudentAttendanceController {

    private final AttendanceService attendanceService;

    @GetMapping
    public ResponseEntity<List<AttendanceSummeryDto>> getMyAttendance(
            Authentication authentication) {

        String username = authentication.getName();

        List<AttendanceSummeryDto> response =
                attendanceService.getStudentAttendanceSummary(username);

        return ResponseEntity.ok(response);
    }
}
