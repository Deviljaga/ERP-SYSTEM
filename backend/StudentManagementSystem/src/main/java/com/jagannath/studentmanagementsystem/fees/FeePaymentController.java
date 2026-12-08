package com.jagannath.studentmanagementsystem.fees;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/fee-payments")
@RequiredArgsConstructor
public class FeePaymentController {

    private final FeePaymentService feePaymentService;

    // CREATE PAYMENT
    @PostMapping
    public ResponseEntity<FeePaymentResponseDto> createFeePayment(
            @Valid @RequestBody FeePaymentReqDto dto) {

        FeePaymentResponseDto response =
                feePaymentService.createFeePayment(dto);

        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }

    // GET ALL PAYMENTS
    @GetMapping
    public ResponseEntity<List<FeePaymentResponseDto>> getAllFeePayments() {

        return ResponseEntity.ok(
                feePaymentService.getAllFeePayments());
    }

    // GET PAYMENT BY ID
    @GetMapping("/{id}")
    public ResponseEntity<FeePaymentResponseDto> getFeePaymentById(
            @PathVariable Long id) {

        return ResponseEntity.ok(
                feePaymentService.getFeePaymentById(id));
    }

    // GET PAYMENTS BY STUDENT ID
    @GetMapping("/student/{studentId}")
    public ResponseEntity<List<FeePaymentResponseDto>> getPaymentsByStudentId(
            @PathVariable Long studentId) {

        return ResponseEntity.ok(
                feePaymentService.getPaymentsByStudentId(studentId));
    }

    // GET PAYMENTS BY FEE ID
    @GetMapping("/fee/{feeId}")
    public ResponseEntity<List<FeePaymentResponseDto>> getPaymentsByFeeId(
            @PathVariable Long feeId) {

        return ResponseEntity.ok(
                feePaymentService.getPaymentsByFeeId(feeId));
    }
}
