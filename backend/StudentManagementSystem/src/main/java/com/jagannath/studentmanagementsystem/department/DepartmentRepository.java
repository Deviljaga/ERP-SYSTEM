package com.jagannath.studentmanagementsystem.department;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface DepartmentRepository extends JpaRepository<Department,Long> {
    boolean existsByDepartmentNameIgnoreCaseAndProgram_Id(
            String departmentName,
            Long programId
    );

    boolean existsByDepartmentNameIgnoreCaseAndProgram_IdAndIdNot(
            String departmentName,
            Long programId,
            Long id
    );
}
