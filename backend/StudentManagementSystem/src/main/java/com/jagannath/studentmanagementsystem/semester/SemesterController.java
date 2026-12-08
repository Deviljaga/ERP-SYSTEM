package com.jagannath.studentmanagementsystem.semester;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/semesters")
@RequiredArgsConstructor
public class SemesterController {

    private final com.jagannath.studentmanagementsystem.semester.SemesterService semesterService;

    // CREATE SEMESTER
    @PostMapping("/create")
    public ResponseEntity<SemResDto> createSemester(
            @Valid @RequestBody SemReqDto dto) {

        SemResDto response = semesterService.createSemester(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL SEMESTERS
    @GetMapping("/getAll")
    public ResponseEntity<List<SemResDto>> getAllSemesters() {

        List<SemResDto> semesters = semesterService.getAllSemesters();

        return ResponseEntity.ok(semesters);
    }

    // GET SEMESTER BY ID
    @GetMapping("/getOne/{id}")
    public ResponseEntity<SemResDto> getSemesterById(
            @PathVariable Long id) {

        SemResDto response = semesterService.getSemesterById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE SEMESTER
    @PutMapping("/update/{id}")
    public ResponseEntity<SemResDto> updateSemester(
            @PathVariable Long id,
            @Valid @RequestBody SemReqDto dto) {

        SemResDto response = semesterService.updateSemester(id, dto);

        return ResponseEntity.ok(response);
    }

    // DELETE SEMESTER
    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Void> deleteSemester(@PathVariable Long id) {

        semesterService.deleteSemester(id);

        return ResponseEntity.noContent().build();
    }
}
