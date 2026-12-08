package com.jagannath.studentmanagementsystem.students;

import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/student")
@RequiredArgsConstructor
public class StudentPortalController {

    private final StudentService studentService;

    @GetMapping("/profile")
    public ResponseEntity<StudentResDto> getMyProfile(
            Authentication authentication) {

        StudentResDto response =
                studentService.getMyProfile(authentication.getName());

        return ResponseEntity.ok(response);
    }
}
