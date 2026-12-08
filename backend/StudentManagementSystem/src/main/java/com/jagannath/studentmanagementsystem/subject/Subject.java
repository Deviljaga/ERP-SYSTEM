package com.jagannath.studentmanagementsystem.subject;

import com.jagannath.studentmanagementsystem.attendance.Attendance;
import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.semester.Semester;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class Subject {
//subject dbms
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank
    private String subjectCode;

    @NotBlank
    private String subjectName;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "department_id")
    private Department department;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "semester_id")
    private Semester semester;

    @OneToMany(mappedBy = "subject")
    private List<Attendance> attendances = new ArrayList<>();
}
