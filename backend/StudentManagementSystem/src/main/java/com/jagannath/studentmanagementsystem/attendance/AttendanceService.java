package com.jagannath.studentmanagementsystem.attendance;

import com.jagannath.studentmanagementsystem.enums.AttendanceStatus;
import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import com.jagannath.studentmanagementsystem.students.Student;
import com.jagannath.studentmanagementsystem.students.StudentRepository;
import com.jagannath.studentmanagementsystem.subject.Subject;
import com.jagannath.studentmanagementsystem.subject.SubjectRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class AttendanceService {
    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;
    private final SubjectRepository subjectRepository;


    @Transactional
    public AttendanceResponseDto createAttendance(AttendanceReqDto dto) {

        Student student = studentRepository.findById(dto.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + dto.studentId()));

        Subject subject = subjectRepository.findById(dto.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subject not found with ID: " + dto.subjectId()));

        if (attendanceRepository.existsByStudent_IdAndSubject_IdAndAttendanceDate(
                dto.studentId(), dto.subjectId(), dto.attendanceDate())) {

            throw new ResourceAlreadyExistsException(
                    "Attendance already exists for this student on this date");
        }

        Attendance attendance = new Attendance();

        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setAttendanceDate(dto.attendanceDate());
        attendance.setStatus(dto.status());

        Attendance savedAttendance = attendanceRepository.save(attendance);

        return AttendanceResponseDto.from(savedAttendance);
    }

    // GET ALL ATTENDANCE
    public List<AttendanceResponseDto> getAllAttendance() {

        return attendanceRepository.findAll()
                .stream()
                .map(AttendanceResponseDto::from)
                .toList();
    }


    // STUDENT SUBJECT-WISE ATTENDANCE
    public List<AttendanceSummeryDto> getStudentAttendanceSummary(String username) {

        Student student = studentRepository.findByUser_Username(username);

        if (student == null) {
            throw new ResourceNotFoundException(
                    "Student not found for username: " + username);
        }

        List<Attendance> attendanceList =
                attendanceRepository.findAllByStudent_Id(student.getId());

        return attendanceList.stream()
                .collect(Collectors.groupingBy(
                        attendance -> attendance.getSubject().getId(),
                        LinkedHashMap::new,
                        Collectors.toList()
                ))
                .values()
                .stream()
                .map(records -> {

                    String subjectName =
                            records.get(0).getSubject().getSubjectName();

                    long totalClasses = records.size();

                    long present = records.stream()
                            .filter(a -> a.getStatus() == AttendanceStatus.PRESENT)
                            .count();

                    long absent = records.stream()
                            .filter(a -> a.getStatus() == AttendanceStatus.ABSENT)
                            .count();

                    double percentage =
                            Math.round((present * 10000.0) / totalClasses) / 100.0;

                    return new AttendanceSummeryDto(
                            subjectName,
                            totalClasses,
                            present,
                            absent,
                            percentage
                    );
                })
                .toList();
    }

    // GET ATTENDANCE BY ID
    public AttendanceResponseDto getAttendanceById(Long id) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found with ID: " + id));

        return AttendanceResponseDto.from(attendance);
    }

    // UPDATE ATTENDANCE
    @Transactional
    public AttendanceResponseDto updateAttendance(
            Long id, AttendanceReqDto dto) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found with ID: " + id));

        Student student = studentRepository.findById(dto.studentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + dto.studentId()));

        Subject subject = subjectRepository.findById(dto.subjectId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subject not found with ID: " + dto.subjectId()));

        if (attendanceRepository
                .existsByStudent_IdAndSubject_IdAndAttendanceDateAndIdNot(
                        dto.studentId(),
                        dto.subjectId(),
                        dto.attendanceDate(),
                        id)) {

            throw new ResourceAlreadyExistsException(
                    "Attendance already exists for this student on this date");
        }

        attendance.setStudent(student);
        attendance.setSubject(subject);
        attendance.setAttendanceDate(dto.attendanceDate());
        attendance.setStatus(dto.status());

        Attendance updatedAttendance = attendanceRepository.save(attendance);

        return AttendanceResponseDto.from(updatedAttendance);
    }

    // DELETE ATTENDANCE
    @Transactional
    public void deleteAttendance(Long id) {

        Attendance attendance = attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Attendance not found with ID: " + id));

        attendanceRepository.delete(attendance);
    }
}
