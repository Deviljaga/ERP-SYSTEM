package com.jagannath.studentmanagementsystem.attendance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface AttendanceRepository extends JpaRepository< Attendance,Long> {
    boolean existsByStudent_IdAndSubject_IdAndAttendanceDate(
            Long studentId,
            Long subjectId,
            LocalDate attendanceDate
    );

    boolean existsByStudent_IdAndSubject_IdAndAttendanceDateAndIdNot(
            Long studentId,
            Long subjectId,
            LocalDate attendanceDate,
            Long id
    );

    List<Attendance> findAllByStudent_Id(Long studentId);
}
