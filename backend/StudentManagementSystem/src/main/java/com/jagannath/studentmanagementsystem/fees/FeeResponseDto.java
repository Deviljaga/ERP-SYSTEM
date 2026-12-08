package com.jagannath.studentmanagementsystem.fees;

import java.math.BigDecimal;

public record FeeResponseDto(
        Long id,
        BigDecimal totalAmount,
        BigDecimal paidAmount,
        BigDecimal dueAmount,
        String studentName,
        String registrationNumber
) {
    public static FeeResponseDto from(Fee fee) {
        return new FeeResponseDto(
                fee.getId(),
                fee.getTotalAmount(),
                fee.getPaidAmount(),
                fee.getDueAmount(),
                fee.getStudent().getName(),
                fee.getStudent().getRegdno()
        );
    }
}
