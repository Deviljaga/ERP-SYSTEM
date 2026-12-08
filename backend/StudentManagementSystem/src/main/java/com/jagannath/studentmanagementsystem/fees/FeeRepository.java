package com.jagannath.studentmanagementsystem.fees;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface FeeRepository extends JpaRepository<Fee,Long> {
    boolean existsByStudent_Id(Long studentId);

    Optional<Fee> findByStudent_Id(Long studentId);

    Optional<Fee> findByStudent_User_Username(String username);
}
