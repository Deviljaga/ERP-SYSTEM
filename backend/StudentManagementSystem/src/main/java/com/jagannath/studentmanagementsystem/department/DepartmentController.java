package com.jagannath.studentmanagementsystem.department;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Optional;


@RestController
@RequestMapping("/api/admin/dept")
public class DepartmentController {

    private final DepartmentService service;

    public DepartmentController(DepartmentService service) {
        this.service = service;
    }


    @PostMapping("/create")
    public ResponseEntity<DepartmentResDto> createDepartment(@RequestBody DepartmentReqDto dto){
        DepartmentResDto resDto = service.createDepartment(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(resDto);
    }

    @GetMapping("/getOne/{id}")
    public ResponseEntity<Optional<Department>> GetDepartmentById(@PathVariable Long id){
        Optional<Department> response = service.getAllDepartmentsById(id);

        return ResponseEntity.ok(response);
    }

    @GetMapping("/getAll")
    public ResponseEntity<List<DepartmentResDto>> getAllPrograms() {
        List<DepartmentResDto> programs = service.getAllDepartment();

        return ResponseEntity.ok(programs);

    }


    @PutMapping("/update/{id}")
    public ResponseEntity<DepartmentResDto> updateDepartment(@PathVariable Long id, @RequestBody DepartmentReqDto dto){

        DepartmentResDto resDto = service.updateDepartment(id,dto);

        return ResponseEntity.ok(resDto);

    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteDepartment(@PathVariable Long id) {

        service.deleteDepartment(id);

        return ResponseEntity.noContent().build();
    }
}
