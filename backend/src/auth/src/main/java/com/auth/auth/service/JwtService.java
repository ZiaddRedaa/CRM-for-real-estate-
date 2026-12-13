package com.auth.auth.service;

import com.auth.auth.entity.User;
import org.springframework.stereotype.Service;
import org.springframework.security.oauth2.jwt.*;
import org.springframework.security.oauth2.jose.jws.SignatureAlgorithm;
import java.time.Instant;

@Service
public class JwtService {
    public static final String ISSUER = "crm-auth";
    public static final long EXPIRES_IN_SECONDS = 900;


    private final JwtEncoder encoder;
    public JwtService(JwtEncoder encoder) {
        this.encoder = encoder;
    }

    public String generateToken(User user) {

        Instant now = Instant.now();
        JwtClaimsSet claims = JwtClaimsSet.builder()

            .issuer(ISSUER)
            .issuedAt(now)
            .expiresAt(now.plusSeconds(EXPIRES_IN_SECONDS))
            .subject(String.valueOf(user.getId()) )
            .claim("email", user.getEmail())
            .claim("role", user.getRole().name())
            .claim("token_version", user.getTokenVersion())
            .build();
        JwsHeader header = JwsHeader
            .with(SignatureAlgorithm.RS256)
            .build();

        return encoder.encode(
            JwtEncoderParameters.from(header, claims)
        ).getTokenValue();
    }
}
