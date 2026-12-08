package com.jagannath.studentmanagementsystem.semester;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SemesterRepository extends JpaRepository<Semester,Long> {
    boolean existsBySemesterNumAndProgram_IdAndIdNot(
            Integer semesterNum,
            Long programId,
            Long id
    );

    boolean existsBySemesterNumAndProgram_Id(String s, Long aLong);
}
