package com.jagannath.studentmanagementsystem.subject;

import com.jagannath.studentmanagementsystem.department.DepartmentRepository;
import com.jagannath.studentmanagementsystem.semester.SemesterRepository;
import com.jagannath.studentmanagementsystem.department.Department;
import com.jagannath.studentmanagementsystem.semester.Semester;
import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.RequestBody;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SubjectService {

    private final SubjectRepository repository;
    private final DepartmentRepository drepository;
    private final SemesterRepository semesterRepository;



    @Transactional
    public SubResDto createSubject(SubReqDto dto) {

        // 1. Validate subject name
        if (dto.subjectName() == null || dto.subjectName().isBlank()) {
            throw new IllegalArgumentException("Subject name is required");
        }

        String subjectName = dto.subjectName().trim();

        // 2. Validate Department ID
        if (dto.departmentId() == null) {
            throw new IllegalArgumentException("Department ID is required");
        }

        Department department = drepository.findById(dto.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with ID: " + dto.departmentId()
                ));

        // 3. Validate Semester ID
        if (dto.semesterId() == null) {
            throw new IllegalArgumentException("Semester ID is required");
        }

        Semester semester = semesterRepository.findById(dto.semesterId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semester not found with ID: " + dto.semesterId()
                ));

        // 4. Department and Semester must belong to same Program
        if (!department.getProgram().getId()
                .equals(semester.getProgram().getId())) {

            throw new IllegalArgumentException(
                    "Department and Semester must belong to the same Program"
            );
        }

        // 5. Duplicate Subject validation
        if (repository.existsBySubjectNameIgnoreCaseAndDepartment_IdAndSemester_Id(
                subjectName,
                dto.departmentId(),
                dto.semesterId())) {

            throw new ResourceAlreadyExistsException(
                    "Subject already exists: " + subjectName
            );
        }

        // 6. Create Subject
        Subject subject = new Subject();
        subject.setSubjectCode(dto.subjectCode().trim());
        subject.setSubjectName(subjectName);
        subject.setDepartment(department);
        subject.setSemester(semester);

        // 7. Save
        Subject savedSubject = repository.save(subject);

        // 8. Return response DTO
        return SubResDto.from(savedSubject);
    }


    public List<SubResDto> getAllSubject(){

        List<Subject> subjects = repository.findAll();

        return subjects.stream().map(SubResDto::from).toList();

    }


    public SubResDto getSubjectById(Long id){
        Subject subject = repository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("Subject not found with id: " + id));

        return SubResDto.from(subject);
    }

    @Transactional
    public SubResDto updateSubject(Long id,SubReqDto dto){

        Subject subject = repository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("subject not found try another one"));
        String subjectName = dto.subjectName();

        Department department = drepository.findById(dto.departmentId())
                .orElseThrow(()->new ResourceNotFoundException("department not found try another one"));

        Semester semester = semesterRepository.findById(dto.semesterId())
                .orElseThrow(()->new ResourceNotFoundException("semester not found try another one"));

        if(!department.getProgram().getId().equals(semester.getProgram().getId())){
            throw new IllegalArgumentException(
                    "Department and Semester must belong to the same Program"
            );
        }

        if(repository.existsBySubjectNameIgnoreCaseAndDepartment_IdAndSemester_IdAndIdNot(subjectName, dto.departmentId(), dto.semesterId(),id)){
            throw new ResourceAlreadyExistsException(
                    "Subject already exists: " + subjectName
            );
        }

        subject.setSubjectName(dto.subjectName());
        subject.setDepartment(department);
        subject.setSemester(semester);

        Subject updatedSubject = repository.save(subject);

        return SubResDto.from(updatedSubject);



    }

    @Transactional
    public void deleteSubject(Long id) {

        Subject subject = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Subject not found with id: " + id
                ));

        if (!subject.getAttendances().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete subject because attendance records exist"
            );
        }

        repository.delete(subject);
    }





}
