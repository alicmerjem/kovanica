package com.kovanica.backend.auth;

import com.kovanica.backend.auth.dto.AuthResponse;
import com.kovanica.backend.user.User;
import org.springframework.security.oauth2.jose.jws.MacAlgorithm;
import org.springframework.security.oauth2.jwt.JwsHeader;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class TokenService {
    private final JwtEncoder jwtEncoder;
    private final JwtProperties jwtProperties;

    public TokenService(JwtEncoder jwtEncoder, JwtProperties jwtProperties) {
        this.jwtEncoder = jwtEncoder;
        this.jwtProperties = jwtProperties;
    }

    public AuthResponse issueToken(User user) {
        Instant now = Instant.now();
        long expiresInSeconds = jwtProperties.expirationMinutes() * 60;

        JwtClaimsSet claims = JwtClaimsSet.builder()
        .issuer("kovanica").issuedAt(now).expiresAt(now.plusSeconds(expiresInSeconds)).subject(user.getId().toString()).claim("email", user.getEmail()).claim("scope", user.getRole().name()).build();

        JwsHeader header = JwsHeader.with(MacAlgorithm.HS256).build();
        String token = jwtEncoder.encode(JwtEncoderParameters.from(header, claims)).getTokenValue();

        return new AuthResponse(token, "Bearer", expiresInSeconds);
    }
}
