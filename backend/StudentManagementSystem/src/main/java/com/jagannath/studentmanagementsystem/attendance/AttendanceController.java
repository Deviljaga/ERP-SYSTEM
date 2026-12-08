package com.jagannath.studentmanagementsystem.attendance;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/attendance")
public class AttendanceController {
    private final AttendanceService attendanceService;


    @PostMapping("/create")
    public ResponseEntity<AttendanceResponseDto> createAttendance(
            @Valid @RequestBody AttendanceReqDto dto) {

        AttendanceResponseDto response =
                attendanceService.createAttendance(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<AttendanceResponseDto>> getAllAttendance() {

        List<AttendanceResponseDto> response =
                attendanceService.getAllAttendance();

        return ResponseEntity.ok(response);
    }

    // GET BY ID
    @GetMapping("/getOne/{id}")
    public ResponseEntity<AttendanceResponseDto> getAttendanceById(
            @PathVariable Long id) {

        AttendanceResponseDto response =
                attendanceService.getAttendanceById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE
    @PutMapping("/update/{id}")
    public ResponseEntity<AttendanceResponseDto> updateAttendance(
            @PathVariable Long id,
            @Valid @RequestBody AttendanceReqDto dto) {

        AttendanceResponseDto response =
                attendanceService.updateAttendance(id, dto);

        return ResponseEntity.ok(response);
    }

    // DELETE
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteAttendance(
            @PathVariable Long id) {

        attendanceService.deleteAttendance(id);

        return ResponseEntity.noContent().build();
    }
}
