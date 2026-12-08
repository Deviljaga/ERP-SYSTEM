package com.jagannath.studentmanagementsystem.fees;

import com.jagannath.studentmanagementsystem.enums.PaymentStatus;

import java.math.BigDecimal;
import java.time.LocalDate;

public record FeePaymentReqDto(
        Long feeId,
        BigDecimal amount,
        PaymentStatus status
) {}
