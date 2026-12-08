package com.jagannath.studentmanagementsystem.department;

import com.jagannath.studentmanagementsystem.program.ProgramRepository;
import com.jagannath.studentmanagementsystem.program.Program;
import com.jagannath.studentmanagementsystem.exceptions.ResourceAlreadyExistsException;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.Optional;

@Service
public class DepartmentService {

    private final DepartmentRepository repository;
    private final ProgramRepository programRepository;

    public DepartmentService(DepartmentRepository repository, ProgramRepository programRepository) {
        this.repository = repository;
        this.programRepository = programRepository;
    }

    @Transactional
    public DepartmentResDto createDepartment(DepartmentReqDto dto){
       String departmentName= dto.departmentName().trim();

       Program program = programRepository.findById(dto.programId())
               .orElseThrow(()->new ResourceNotFoundException("program not found with id"+dto.programId()));

       if(repository.existsByDepartmentNameIgnoreCaseAndProgram_Id(departmentName, dto.programId())){
           throw new ResourceAlreadyExistsException("department already exist with this program"+departmentName);
       }

       Department department = new Department();
       department.setDepartmentName(departmentName);
       department.setProgram(program);

       Department savedDept = repository.save(department);

       return DepartmentResDto.from(savedDept);

    }




    public List<DepartmentResDto> getAllDepartment(){

        List<Department> departments = repository.findAll();

        return departments.stream().map(DepartmentResDto::from).toList();

    }




    public Optional<Department> getAllDepartmentsById(Long id){
        Optional<Department> departments = repository.findById(id);

        return departments;
    }




    public DepartmentResDto updateDepartment(Long id,DepartmentReqDto dto){
        Department department = repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Department not found with id: " + id
                ));

        String departmentName = dto.departmentName().trim();

        Program program = programRepository.findById(dto.programId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Program not found with id: " + dto.programId()
                ));

        if (repository.existsByDepartmentNameIgnoreCaseAndProgram_IdAndIdNot(
                departmentName, dto.programId(), id)) {

            throw new ResourceAlreadyExistsException(
                    "Department already exists in this program: " + departmentName
            );
        }

        department.setDepartmentName(departmentName);
        department.setProgram(program);

        Department updatedDepartment = repository.save(department);

        return DepartmentResDto.from(updatedDepartment);

    }





    public void deleteDepartment(Long id){

        Department department = repository.findById(id)
                        .orElseThrow(()-> new ResourceNotFoundException("department of that id doesnot exists"));

        repository.deleteById(id);


    }
}
