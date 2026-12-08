package com.jagannath.studentmanagementsystem.faculty;

import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.users.User;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.Year;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Faculty{

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    @NotBlank
    private String name;

    @NotBlank
    private String email;


    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[0-9]{10,12}$",
            message = "Phone number must contain 10 to 12 digits"
    )
    @Column(nullable = false, length = 12)
    private String phone;

    @NotBlank
    @Column(unique = true)
    private String empCode;

    @PrePersist
    public void generateRegistrationNumber() {

        String uuid = UUID.randomUUID()
                .toString()
                .replace("-", "")
                .substring(0, 8)
                .toUpperCase();

        empCode =
                "FAC-" + Year.now().getValue() + "-" + uuid;
    }

    // Validate registration number format
    public boolean isValidRegistrationNumber() {

        return empCode != null &&
                empCode.matches(
                        "^FAC-\\d{4}-[A-F0-9]{8}$"
                );
    }
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "department_id",
            nullable = false
    )
    private Department department;

    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;



}
