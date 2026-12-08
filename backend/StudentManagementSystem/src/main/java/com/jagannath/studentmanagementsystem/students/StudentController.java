package com.jagannath.studentmanagementsystem.students;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/student")
@RequiredArgsConstructor
public class StudentController {

    private final StudentService studentService;

    // CREATE STUDENT
    @PostMapping("/create")
    public ResponseEntity<StudentResDto> createStudent(
            @Valid @RequestBody StudentReqDto dto) {

        StudentResDto response = studentService.createStudent(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL STUDENTS
    @GetMapping("/getAll")
    public ResponseEntity<List<StudentResDto>> getAllStudents() {

        List<StudentResDto> response =
                studentService.getAllStudents();

        return ResponseEntity.ok(response);
    }

    // GET STUDENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<StudentResDto> getStudentById(
            @PathVariable Long id) {

        StudentResDto response =
                studentService.getStudentById(id);

        return ResponseEntity.ok(response);
    }

    // UPDATE STUDENT
    @PutMapping("/{id}")
    public ResponseEntity<StudentResDto> updateStudent(
            @PathVariable Long id,
            @Valid @RequestBody StudentReqDto dto) {

        StudentResDto response =
                studentService.updateStudent(id, dto);

        return ResponseEntity.ok(response);
    }

    // DELETE STUDENT
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteStudent(@PathVariable Long id) {

        studentService.deleteStudent(id);

        return ResponseEntity.noContent().build();
    }

    @GetMapping("/profile")
    public ResponseEntity<StudentResDto> getMyProfile(
            Authentication authentication) {

        StudentResDto response =
                studentService.getMyProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }
}
