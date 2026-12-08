package com.jagannath.studentmanagementsystem.program;

import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class ProgramService {
    private final ProgramRepository programRepository;

    public ProgramService(ProgramRepository programRepository) {
        this.programRepository = programRepository;
    }

    @Transactional
    public ProgramResDto createProgram(ProgramReqDto dto){
        String programName = dto.programName().trim();

        if(programRepository.existsByProgramNameIgnoreCase(programName)){
            throw new ResourceAlreadyExistsException("already exists"+programName);
        }

        Program program = new Program();
        program.setProgramName(programName);
        Program savedProgram = programRepository.save(program);
        return ProgramResDto.from(savedProgram);
    }

    public List<ProgramResDto> getAllPrograms(){
        List<Program> programs = programRepository.findAll();

        return programs.stream().map(ProgramResDto::from).toList();
    }

    public Optional<Program> getAllProgramsById(Long id){
         Optional<Program> programs = programRepository.findById(id);

        return programs;
    }

    public ProgramResDto updateProgram(Long id,ProgramReqDto dto){
        Program program = programRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("not found"));

        String programName = dto.programName();

        if(programRepository.existsByProgramNameIgnoreCase(programName)){
            throw new ResourceAlreadyExistsException("this is already exists");
        }

        program.setProgramName(programName);

        Program updatedProgram = programRepository.save(program);

        return ProgramResDto.from(updatedProgram);

    }
    public void deleteProgram(Long id){
        Program program = programRepository.findById(id)
                .orElseThrow(()->new ResourceNotFoundException("not found this id of program"+id));

       programRepository.deleteById(id);
    }
}
