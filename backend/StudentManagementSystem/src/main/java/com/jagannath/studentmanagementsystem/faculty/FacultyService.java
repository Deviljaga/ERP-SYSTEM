package com.jagannath.studentmanagementsystem.faculty;

import com.jagannath.studentmanagementsystem.department.DepartmentRepository;
import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class FacultyService {
    private final FacultyRepository facultyRepository;
    private final DepartmentRepository departmentRepository;

    @Transactional
    public FacultyResDto createFaculty(FacultyReqDto dto) {

        String email = dto.email().trim().toLowerCase();
        String name = dto.name().trim();

        if (facultyRepository.existsByEmailIgnoreCase(email)) {
            throw new ResourceAlreadyExistsException(
                    "Faculty email already exists: " + email
            );
        }

        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + dto.departmentId()
                ));

        Faculty faculty = new Faculty();
        faculty.setName(name);
        faculty.setEmail(email);
        faculty.setPhone(dto.phone());
        faculty.setDepartment(department);

        Faculty savedFaculty = facultyRepository.save(faculty);

        return FacultyResDto.from(savedFaculty);
    }


    public List<FacultyResDto> getAllFaculties() {

        List<Faculty> faculties = facultyRepository.findAll();

        return faculties.stream()
                .map(FacultyResDto::from)
                .toList();
    }


    public FacultyResDto getFacultyById(Long id) {

        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Faculty not found with id: " + id
                ));

        return FacultyResDto.from(faculty);
    }


    @Transactional
    public FacultyResDto updateFaculty(Long id, FacultyReqDto dto) {

        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Faculty not found with id: " + id
                ));

        String email = dto.email().trim().toLowerCase();
        String name = dto.name().trim();

        if (facultyRepository.existsByEmailIgnoreCaseAndIdNot(email, id)) {
            throw new ResourceAlreadyExistsException(
                    "Faculty email already exists: " + email
            );
        }

        Department department = departmentRepository.findById(dto.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + dto.departmentId()
                ));

        faculty.setName(name);
        faculty.setEmail(email);
        faculty.setPhone(dto.phone());
        faculty.setDepartment(department);
        Faculty updatedFaculty = facultyRepository.save(faculty);
        return FacultyResDto.from(updatedFaculty);
    }

    @Transactional
    public void deleteFaculty(Long id) {

        Faculty faculty = facultyRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Faculty not found with id: " + id
                ));

        facultyRepository.delete(faculty);
    }

}
