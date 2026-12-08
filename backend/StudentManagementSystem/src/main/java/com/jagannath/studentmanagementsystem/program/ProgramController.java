package com.jagannath.studentmanagementsystem.program;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;

@RestController
@RequestMapping("/api/admin/program")
public class ProgramController {
    private final ProgramService programService;

    public ProgramController(ProgramService programService) {
        this.programService = programService;
    }

  @PostMapping("/create")
    public ResponseEntity<ProgramResDto> createProgram(@RequestBody ProgramReqDto dto){
        ProgramResDto response = programService.createProgram(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
  }

  @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<Program>> GetProgramById(@PathVariable Long id){
      Optional<Program> response = programService.getAllProgramsById(id);

      return ResponseEntity.ok(response);
  }

  @GetMapping("/getAll")
    public ResponseEntity<List<ProgramResDto>> getAllPrograms(){
        List<ProgramResDto> programs = programService.getAllPrograms();

        return ResponseEntity.ok(programs);
  }

  @PutMapping("/update/{id}")
    public ResponseEntity<ProgramResDto> updateProgram(@PathVariable Long id, @RequestBody ProgramReqDto dto){

        ProgramResDto resDto = programService.updateProgram(id,dto);

        return ResponseEntity.ok(resDto);

  }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteProgram(@PathVariable Long id) {

        programService.deleteProgram(id);

        return ResponseEntity.noContent().build();
    }


}
