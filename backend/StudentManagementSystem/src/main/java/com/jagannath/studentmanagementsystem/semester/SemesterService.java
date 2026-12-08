package com.jagannath.studentmanagementsystem.semester;

import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.program.ProgramRepository;
import com.jagannath.studentmanagementsystem.program.Program;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class SemesterService {

    private final SemesterRepository semesterRepository;
    private final ProgramRepository programRepository;

    @Transactional
    public SemResDto createSemester(SemReqDto dto) {

        String semesterName = dto.semesterName().trim();

        Program program = programRepository.findById(dto.programId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program not found with id: " + dto.programId()
                ));

        if (semesterRepository.existsBySemesterNumAndProgram_Id(
                dto.semesterNum(), dto.programId())) {

            throw new ResourceAlreadyExistsException(
                    "Semester " + dto.semesterNum()
                            + " already exists in this program"
            );
        }

        Semester semester = new Semester();
        semester.setSemesterName(semesterName);
        semester.setSemesterNum(Integer.valueOf(dto.semesterNum()));
        semester.setProgram(program);

        Semester savedSemester = semesterRepository.save(semester);

        return SemResDto.from(savedSemester);
    }


    public List<SemResDto> getAllSemesters() {

        List<Semester> semesters = semesterRepository.findAll();

        return semesters.stream()
                .map(SemResDto::from)
                .toList();
    }

    public SemResDto getSemesterById(Long id) {

        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semester not found with id: " + id
                ));

        return SemResDto.from(semester);
    }


    @Transactional
    public SemResDto updateSemester(Long id, SemReqDto dto) {

        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semester not found with id: " + id
                ));

        String semesterName = dto.semesterName().trim();

        Program program = programRepository.findById(dto.programId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program not found with id: " + dto.programId()
                ));

        if (semesterRepository.existsBySemesterNumAndProgram_IdAndIdNot(
                Integer.valueOf(dto.semesterNum()), dto.programId(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Semester " + dto.semesterNum()
                            + " already exists in this program"
            );
        }

        semester.setSemesterName(semesterName);
        semester.setSemesterNum(Integer.valueOf(dto.semesterNum()));
        semester.setProgram(program);

        Semester updatedSemester = semesterRepository.save(semester);

        return SemResDto.from(updatedSemester);
    }

    @Transactional
    public void deleteSemester(Long id) {

        Semester semester = semesterRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Semester not found with id: " + id
                ));

        if (!semester.getSubs().isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete semester because subjects are assigned to it"
            );
        }

        semesterRepository.delete(semester);
    }


}
