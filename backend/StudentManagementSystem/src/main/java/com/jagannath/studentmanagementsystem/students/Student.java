package com.jagannath.studentmanagementsystem.students;

import com.jagannath.studentmanagementsystem.attendance.Attendance;
import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.users.User;
import com.jagannath.studentmanagementsystem.enums.Gender;
import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.fees.Fee;
import com.jagannath.studentmanagementsystem.program.Program;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
import lombok.*;

import java.time.LocalDate;
import java.time.Year;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Student {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String name;

    @NotBlank
    @Email
    @Column(unique = true)
    private String email;

    @NotBlank(message = "Phone number is required")
    @Pattern(
            regexp = "^[0-9]{10,12}$",
            message = "Phone number must contain 10 to 12 digits"
    )
    @Column(nullable = false, length = 12)
    private String phone;

    private String address;

    @Enumerated(EnumType.STRING)
    private Gender gender;

    @NotBlank
    @Column(unique = true)
    private String regdno;

    @PrePersist
    public void generateRegistrationNumber() {
        if (regdno == null) {
            String uuid = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase();

            regdno = "STU-" + Year.now().getValue() + "-" + uuid;
        }
    }

    // Validate registration number format
    public boolean isValidRegistrationNumber() {

        return regdno != null &&
                regdno.matches(
                        "^STU-\\d{4}-[A-F0-9]{8}$"
                );
    }

    @Column(name = "date_of_birth", nullable = false)
    private LocalDate dob;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id", nullable = false)
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(
            name = "program_id",
            nullable = false
    )
    private Program program;

    @Enumerated(EnumType.STRING)
    private Role role;

    @OneToMany(mappedBy = "student")
    private List<Attendance> attendances = new ArrayList<>();


    @OneToMany(mappedBy = "student")
    private List<Fee> fees = new ArrayList<>();

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", unique = true)
    private User user;

}
