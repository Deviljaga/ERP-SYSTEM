package com.jagannath.studentmanagementsystem.program;




import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.semester.Semester;
import jakarta.persistence.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Table(
        name = "programs",
        uniqueConstraints = {
                @UniqueConstraint(columnNames = "program_code")
        }
)
//btech
public class Program  {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;



    @Column(
            name = "program_name",
//            nullable = false,
            length = 100
    )
    private String programName;



    @OneToMany(mappedBy = "program", fetch = FetchType.LAZY)
    private List<Department> departments = new ArrayList<>();

    @OneToMany(mappedBy = "program")
    private List<Semester> semesters = new ArrayList<>();

    // Getters and Setters

    public Long getId() {
        return id;
    }



    public String getProgramName() {
        return programName;
    }

    public void setProgramName(String programName) {
        this.programName = programName;
    }


}

