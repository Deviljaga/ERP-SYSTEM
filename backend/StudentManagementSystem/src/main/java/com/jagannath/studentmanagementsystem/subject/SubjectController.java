package com.jagannath.studentmanagementsystem.subject;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RequiredArgsConstructor
@RestController
@RequestMapping("/api/admin/subject")
public class SubjectController {

    private final SubjectService service;

    @PostMapping("/create")
    public ResponseEntity<SubResDto> createSubject(@RequestBody SubReqDto dto){

        SubResDto subResDto = service.createSubject(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(subResDto);

    }


    @GetMapping("/getOne/{id}")
    public ResponseEntity<SubResDto> GetSubjectById(@PathVariable Long id){
        SubResDto response = service.getSubjectById(id);

        return ResponseEntity.ok(response);
    }


    @GetMapping("/getAll")
    public ResponseEntity<List<SubResDto>> getAllSubject(){
        List<SubResDto> subjects = service.getAllSubject();

        return ResponseEntity.ok(subjects);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<SubResDto> updateSubject(@PathVariable Long id, @RequestBody SubReqDto dto){

        SubResDto resDto = service.updateSubject(id,dto);

        return ResponseEntity.ok(resDto);

    }


    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSubject(@PathVariable Long id) {

        service.deleteSubject(id);

        return ResponseEntity.noContent().build();
    }
}
