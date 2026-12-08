package com.jagannath.studentmanagementsystem.security;

import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class TokenService {

    private final JwtEncoder encoder;

    private final Duration lifeTime = Duration.ofMinutes(1500);

    public TokenService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String create(Authentication authentication) {

        List<String> roles = authentication
                .getAuthorities()
                .stream()
                .map(GrantedAuthority::getAuthority)
                .map(role -> role.replaceFirst("^ROLE_", ""))
                .toList();

        Instant now = Instant.now();

        JwtClaimsSet claimsSet = JwtClaimsSet.builder()
                .issuer("Jagannath-Das")
                .subject(authentication.getName())
                .issuedAt(now)
                .expiresAt(now.plus(lifeTime))
                .id(UUID.randomUUID().toString())
                .claim("roles", roles)
                .build();

        return encoder.encode(
                JwtEncoderParameters.from(claimsSet)
        ).getTokenValue();
    }

    public long expireInSeconds() {
        return lifeTime.getSeconds();
    }
}
