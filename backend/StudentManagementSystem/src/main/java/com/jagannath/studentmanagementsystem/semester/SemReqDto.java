package com.jagannath.studentmanagementsystem.semester;

public record SemReqDto(
        String semesterName,
        String semesterNum,
        Long programId
) {
}
