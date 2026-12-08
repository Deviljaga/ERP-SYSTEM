package com.jagannath.studentmanagementsystem.fees;

import java.math.BigDecimal;

public record FeeReqDto(
        Long studentId,
        BigDecimal totalAmount
) {}
