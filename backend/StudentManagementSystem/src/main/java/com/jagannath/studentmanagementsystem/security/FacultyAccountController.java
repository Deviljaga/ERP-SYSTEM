package com.jagannath.studentmanagementsystem.security;


import com.jagannath.studentmanagementsystem.auth.dto.FacultyAccountRequestDto;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/admin/faculty-accounts")
public class FacultyAccountController {

    private final FacultyAccountService facultyAccountService;

    public FacultyAccountController(
            FacultyAccountService facultyAccountService) {
        this.facultyAccountService = facultyAccountService;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<String> createFacultyAccount(
            @Valid @RequestBody FacultyAccountRequestDto dto) {

        facultyAccountService.createFacultyAccount(
                dto.empCode(),
                dto.email(),
                dto.username(),
                dto.password()
        );

        return ResponseEntity.status(HttpStatus.CREATED)
                .body("Faculty account created successfully");
    }
}

