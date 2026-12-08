package com.jagannath.studentmanagementsystem.department;


import com.jagannath.studentmanagementsystem.faculty.Faculty;
import com.jagannath.studentmanagementsystem.program.Program;
import com.jagannath.studentmanagementsystem.subject.Subject;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
//cse
@Entity
@Table(
        name = "departments",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "department_code")
        }
)
@Getter
@Setter
@NoArgsConstructor
public class Department {
   @Id
   @GeneratedValue(strategy = GenerationType.IDENTITY)
   private Long id;

    @Column(
            name = "department_code",
            nullable = false,
            unique = true,
            length = 20
    )
    private String departmentCode;

    @Column(
            name = "department_name",
            nullable = false,
            length = 100
    )
    private String departmentName;

    @OneToMany(mappedBy = "department")
    private List<Subject> subjects = new ArrayList<>();


    @PrePersist
    public void generateDepartmentCode() {

        if (departmentCode == null) {
            String uuid = UUID.randomUUID()
                    .toString()
                    .replace("-", "")
                    .substring(0, 8)
                    .toUpperCase();

            departmentCode = "DEPT-" + uuid;
        }
    }



    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "program_id", nullable = false)
    private Program program;

    @OneToMany(mappedBy = "department")
    private List<Faculty> faculties = new ArrayList<>();

    public String getDepartmentCode() {
        return departmentCode;
    }

    public void setDepartmentCode(String departmentCode) {
        this.departmentCode = departmentCode;
    }

    public String getDepartmentName() {
        return departmentName;
    }

    public void setDepartmentName(String departmentName) {
        this.departmentName = departmentName;
    }

}
