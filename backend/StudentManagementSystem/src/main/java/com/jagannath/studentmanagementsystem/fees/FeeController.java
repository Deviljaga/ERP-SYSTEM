package com.jagannath.studentmanagementsystem.fees;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fees")
@RequiredArgsConstructor
public class FeeController {

    private final FeeService feeService;

    @PostMapping
    public ResponseEntity<FeeResponseDto> createFee(
            @Valid @RequestBody FeeReqDto dto) {

        FeeResponseDto response = feeService.createFee(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    @GetMapping
    public ResponseEntity<List<FeeResponseDto>> getAllFees() {

        return ResponseEntity.ok(feeService.getAllFees());
    }

    @GetMapping("/{id}")
    public ResponseEntity<FeeResponseDto> getFeeById(
            @PathVariable Long id) {

        return ResponseEntity.ok(feeService.getFeeById(id));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<FeeResponseDto> getFeeByStudentId(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                feeService.getFeeByStudentId(studentId));
    }

    @PutMapping("/{id}")
    public ResponseEntity<FeeResponseDto> updateFee(
            @PathVariable Long id,
            @Valid @RequestBody FeeReqDto dto) {

        return ResponseEntity.ok(feeService.updateFee(id, dto));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteFee(@PathVariable Long id) {

        feeService.deleteFee(id);

        return ResponseEntity.noContent().build();
    }
}
