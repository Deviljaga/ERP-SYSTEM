package com.jagannath.studentmanagementsystem.subject;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface SubjectRepository extends JpaRepository<Subject,Long> {
    boolean existsBySubjectNameIgnoreCaseAndDepartment_IdAndSemester_Id(
            String subjectName,
            Long departmentId,
            Long semesterId
    );

    boolean existsBySubjectNameIgnoreCaseAndDepartment_IdAndSemester_IdAndIdNot(
            String subjectName,
            Long departmentId,
            Long semesterId,
            Long id
    );
}
