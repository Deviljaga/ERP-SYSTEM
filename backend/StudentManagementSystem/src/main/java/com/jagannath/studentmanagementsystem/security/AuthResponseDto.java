package com.jagannath.studentmanagementsystem.security;

public record AuthResponseDto(
        String accessToken,String tokenType,long expiresIn
) {
}
