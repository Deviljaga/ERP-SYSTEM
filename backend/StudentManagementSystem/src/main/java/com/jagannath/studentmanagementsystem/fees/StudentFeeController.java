package com.jagannath.studentmanagementsystem.fees;

import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/fees")
public class StudentFeeController {

    private final FeeService feeService;
    private final FeePaymentService feePaymentService;

    public StudentFeeController(FeeService feeService, FeePaymentService feePaymentService) {
        this.feeService = feeService;
        this.feePaymentService = feePaymentService;
    }

    @GetMapping
    public ResponseEntity<FeeResponseDto> getMyFee(
            Authentication authentication) {

        FeeResponseDto response =
                feeService.getMyFee(authentication.getName());

        return ResponseEntity.ok(response);
    }

    @GetMapping("/payments")
    public ResponseEntity<List<FeePaymentResponseDto>> getMyPayments(
            Authentication authentication) {

        List<FeePaymentResponseDto> response =
                feePaymentService.getMyPayments(authentication.getName());

        return ResponseEntity.ok(response);
    }
}
