package com.jagannath.studentmanagementsystem.students;

import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.department.DepartmentRepository;
import com.jagannath.studentmanagementsystem.enums.Role;
import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import com.jagannath.studentmanagementsystem.program.Program;
import com.jagannath.studentmanagementsystem.program.ProgramRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StudentService {

    private final StudentRepository studentRepository;
    private final DepartmentRepository departmentRepository;
    private final ProgramRepository programRepository;

    // CREATE STUDENT
    @Transactional
    public StudentResDto createStudent(StudentReqDto dto) {

        String email = dto.email().trim().toLowerCase();

        // Email duplicate check
        if (studentRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceAlreadyExistsException(
                    "Student email already exists: " + email);
        }

        // Fetch Department
        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + dto.departmentId()));

        // Fetch Program
        Program program = programRepository.findById(dto.programId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program not found with ID: " + dto.programId()));

        // Department and Program validation
        if (!department.getProgram().getId().equals(program.getId())) {
            throw new IllegalArgumentException(
                    "Department does not belong to the selected Program");
        }

        // DOB validation
        if (dto.dob().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future");
        }

        // Create Student
        Student student = new Student();

        student.setName(dto.name().trim());
        student.setEmail(email);
        student.setPhone(dto.phone().trim());
        student.setAddress(dto.address());
        student.setGender(dto.gender());
        student.setDob(dto.dob());
        student.setDepartment(department);
        student.setProgram(program);

        // Student role assignment
        student.setRole(Role.STUDENT);

        // Save
        Student savedStudent = studentRepository.save(student);

        return StudentResDto.from(savedStudent);
    }

    // GET ALL STUDENTS
    public List<StudentResDto> getAllStudents() {

        return studentRepository.findAll()
                .stream()
                .map(StudentResDto::from)
                .toList();
    }

    // GET STUDENT BY ID
    public StudentResDto getStudentById(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + id));

        return StudentResDto.from(student);
    }

    // UPDATE STUDENT
    @Transactional
    public StudentResDto updateStudent(Long id, StudentReqDto dto) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + id));

        String email = dto.email().trim().toLowerCase();

        // Duplicate email check excluding current student
        if (studentRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResourceAlreadyExistsException(
                    "Email already exists: " + email);
        }

        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + dto.departmentId()));

        Program program = programRepository.findById(dto.programId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program not found with ID: " + dto.programId()));

        // Department and Program validation
        if (!department.getProgram().getId().equals(program.getId())) {
            throw new IllegalArgumentException(
                    "Department does not belong to the selected Program");
        }

        if (dto.dob().isAfter(LocalDate.now())) {
            throw new IllegalArgumentException(
                    "Date of birth cannot be in the future");
        }

        // Update fields
        student.setName(dto.name().trim());
        student.setEmail(email);
        student.setPhone(dto.phone().trim());
        student.setAddress(dto.address());
        student.setGender(dto.gender());
        student.setDob(dto.dob());
        student.setDepartment(department);
        student.setProgram(program);

        Student updatedStudent = studentRepository.save(student);

        return StudentResDto.from(updatedStudent);
    }

    // DELETE STUDENT
    @Transactional
    public void deleteStudent(Long id) {

        Student student = studentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Student not found with ID: " + id));

        // Prevent deletion if attendance history exists
        if (!student.getAttendances().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete student because attendance records exist");
        }

        // Prevent deletion if fee records exist
        if (!student.getFees().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete student because fee records exist");
        }

        studentRepository.delete(student);
    }

    public StudentResDto getMyProfile(String username) {

        Student student = studentRepository.findByUser_Username(username);

        if (student == null) {
            throw new ResourceNotFoundException(
                    "Student profile not found for username: " + username);
        }

        return StudentResDto.from(student);
    }
}