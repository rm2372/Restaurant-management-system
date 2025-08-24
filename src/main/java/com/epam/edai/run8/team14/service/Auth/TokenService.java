package com.epam.edai.run8.team14.service.Auth;

import com.epam.edai.run8.team14.config.SecurityConfig;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.Authentication;
import org.springframework.security.oauth2.jwt.JwtClaimsSet;
import org.springframework.security.oauth2.jwt.JwtEncoderParameters;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.time.temporal.ChronoUnit;

@Service
@RequiredArgsConstructor
public class TokenService {
    private final SecurityConfig securityConfig;

    public String generateToken(Authentication authentication,String role) throws Exception {
        Instant now= Instant.now();
        JwtClaimsSet jwtClaimsSet= JwtClaimsSet.builder()
                .issuer("Epam Systems")
                .issuedAt(now)
                .subject(authentication.getName())
                .claim("scope",role)
                .expiresAt(now.plus(25, ChronoUnit.MINUTES))
                .build();

        return this.securityConfig.jwtEncoder().encode(JwtEncoderParameters.from(jwtClaimsSet)).getTokenValue();
    }
}
