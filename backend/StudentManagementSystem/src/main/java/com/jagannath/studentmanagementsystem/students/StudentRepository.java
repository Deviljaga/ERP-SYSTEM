package com.jagannath.studentmanagementsystem.students;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface StudentRepository extends JpaRepository<Student,Long> {
    boolean existsByEmailIgnoreCase(String email);

    boolean existsByEmailIgnoreCaseAndIdNot(String email, Long id);

    Student findByRegdnoIgnoreCaseAndEmailIgnoreCase(
            String regdno,
            String email
    );

    Student findByUser_Username(String username);
}
