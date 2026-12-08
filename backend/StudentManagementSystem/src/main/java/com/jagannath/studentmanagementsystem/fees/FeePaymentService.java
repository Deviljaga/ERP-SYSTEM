package com.jagannath.studentmanagementsystem.fees;


import com.jagannath.studentmanagementsystem.enums.PaymentStatus;
import com.jagannath.studentmanagementsystem.exceptions.ResourceNotFoundException;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
public class FeePaymentService {

    private final FeePaymentRepository feePaymentRepository;
    private final FeeRepository feeRepository;

    // CREATE FEE PAYMENT
    @Transactional
    public FeePaymentResponseDto createFeePayment(
            FeePaymentReqDto dto) {

        Fee fee = feeRepository.findById(dto.feeId())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee not found with ID: " + dto.feeId()));

        // Amount validation
        if (dto.amount() == null ||
                dto.amount().compareTo(BigDecimal.ZERO) <= 0) {

            throw new IllegalArgumentException(
                    "Payment amount must be greater than zero");
        }

        // Status validation
        if (dto.status() == null) {
            throw new IllegalArgumentException(
                    "Payment status is required");
        }

        // Check outstanding balance for successful payment
        if (dto.status() == PaymentStatus.SUCCESS &&
                dto.amount().compareTo(fee.getDueAmount()) > 0) {

            throw new IllegalArgumentException(
                    "Payment amount cannot exceed the remaining due amount");
        }

        // Create Payment
        FeePayment payment = new FeePayment();

        payment.setFee(fee);
        payment.setAmount(dto.amount());
        payment.setPaymentDate(LocalDate.now());
        payment.setStatus(dto.status());

        FeePayment savedPayment = feePaymentRepository.save(payment);

        // Update Fee only if payment is successful
        if (dto.status() == PaymentStatus.SUCCESS) {

            BigDecimal newPaidAmount =
                    fee.getPaidAmount().add(dto.amount());

            BigDecimal newDueAmount =
                    fee.getTotalAmount().subtract(newPaidAmount);

            fee.setPaidAmount(newPaidAmount);
            fee.setDueAmount(newDueAmount);

            feeRepository.save(fee);
        }

        return FeePaymentResponseDto.from(savedPayment);
    }

    // GET ALL PAYMENTS
    public List<FeePaymentResponseDto> getAllFeePayments() {

        return feePaymentRepository.findAll()
                .stream()
                .map(FeePaymentResponseDto::from)
                .toList();
    }

    // GET PAYMENT BY ID
    public FeePaymentResponseDto getFeePaymentById(Long id) {

        FeePayment payment = feePaymentRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException(
                        "Fee payment not found with ID: " + id));

        return FeePaymentResponseDto.from(payment);
    }

    // GET PAYMENTS BY STUDENT ID
    public List<FeePaymentResponseDto> getPaymentsByStudentId(
            Long studentId) {

        if (!feeRepository.existsByStudent_Id(studentId)) {
            throw new ResourceNotFoundException(
                    "Fee record not found for student ID: " + studentId);
        }

        return feePaymentRepository.findByFee_Student_Id(studentId)
                .stream()
                .map(FeePaymentResponseDto::from)
                .toList();
    }

    // GET PAYMENTS BY FEE ID
    public List<FeePaymentResponseDto> getPaymentsByFeeId(Long feeId) {

        if (!feeRepository.existsById(feeId)) {
            throw new ResourceNotFoundException(
                    "Fee not found with ID: " + feeId);
        }

        return feePaymentRepository.findByFee_Id(feeId)
                .stream()
                .map(FeePaymentResponseDto::from)
                .toList();
    }

    public List<FeePaymentResponseDto> getMyPayments(String username) {

        return feePaymentRepository
                .findByFee_Student_User_Username(username)
                .stream()
                .map(FeePaymentResponseDto::from)
                .toList();
    }
}

