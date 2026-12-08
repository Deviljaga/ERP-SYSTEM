package com.jagannath.studentmanagementsystem.faculty;

import org.springframework.data.jpa.repository.JpaRepository;

public interface FacultyRepository extends JpaRepository< Faculty,Long> {

    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Faculty findByEmpCodeIgnoreCaseAndEmailIgnoreCase(
            String empCode,
            String email
    );


}
