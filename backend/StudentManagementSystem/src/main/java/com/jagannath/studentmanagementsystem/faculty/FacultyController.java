package com.jagannath.studentmanagementsystem.faculty;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/admin/fac")
public class FacultyController {

    private final FacultyService service;

    public FacultyController(FacultyService service) {
        this.service = service;
    }


    @PostMapping("/create")
    public ResponseEntity<FacultyResDto> createDepartment(@RequestBody FacultyReqDto dto){
        FacultyResDto resDto = service.createFaculty(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resDto);
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<FacultyResDto> GetDepartmentById(@PathVariable Long id){
        FacultyResDto response = service.getFacultyById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<FacultyResDto>> getAllFaculty() {
        List<FacultyResDto> facultys = service.getAllFaculties();

        return ResponseEntity.ok(facultys);

    }


    @PutMapping("/update/{id}")
    public ResponseEntity<FacultyResDto> updateFaculty(@PathVariable Long id, @RequestBody FacultyReqDto dto){

        FacultyResDto resDto = service.updateFaculty(id,dto);

        return ResponseEntity.ok(resDto);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFaculty(@PathVariable Long id) {

        service.deleteFaculty(id);

        return ResponseEntity.noContent().build();
    }
}
