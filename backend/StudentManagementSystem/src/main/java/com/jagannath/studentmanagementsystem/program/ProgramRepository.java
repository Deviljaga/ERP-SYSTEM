package com.jagannath.studentmanagementsystem.program;

import org.springframework.data.jpa.repository.JpaRepository;

public interface ProgramRepository extends JpaRepository<Program,Long> {
    boolean existsByProgramNameIgnoreCase( String programName);

}
