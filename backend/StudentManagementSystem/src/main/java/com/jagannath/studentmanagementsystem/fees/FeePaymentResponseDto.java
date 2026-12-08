package com.jagannath.studentmanagementsystem.fees;

import com.jagannath.studentmanagementsystem.enums.PaymentStatus;
import com.jagannath.studentmanagementsystem.students.Student;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FeePaymentResponseDto(
        Long id,
        BigDecimal amount,
        LocalDate paymentDate,
        PaymentStatus status,
        Long feeId,
        String studentName,
        String registrationNumber

) {
    public static FeePaymentResponseDto from(FeePayment payment) {

        Fee fee = payment.getFee();
        Student student = fee.getStudent();

        return new FeePaymentResponseDto(
                payment.getId(),
                payment.getAmount(),
                payment.getPaymentDate(),
                payment.getStatus(),
                fee.getId(),
                student.getName(),
                student.getRegdno()
        );
    }
}
