package com.example.demo.jws_session19_bai1;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.Test;

import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class TokenServiceTest {

    @Test
    void generatedAccessTokenExpiresAfter15Minutes() {
        TokenService tokenService = new TokenService();

        String token = tokenService.generateAccessToken("customer01");
        Claims claims = tokenService.parseClaims(token);

        long tokenLifetimeMs = claims.getExpiration().getTime() - claims.getIssuedAt().getTime();

        assertEquals(TimeUnit.MINUTES.toMillis(15), TokenService.ACCESS_TOKEN_EXPIRATION_MS);
        assertEquals(TimeUnit.MINUTES.toMillis(15), tokenLifetimeMs);
        assertEquals("customer01", claims.getSubject());
        assertTrue(tokenService.validateToken(token));
    }
}
