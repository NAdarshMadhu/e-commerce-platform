package com.klu.user_service.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Date;

import javax.crypto.SecretKey;

import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;

class JwtServiceTest {

    private final JwtService jwtService = new JwtService();

    private SecretKey serviceKey() {
        return (SecretKey) ReflectionTestUtils.getField(jwtService, "key");
    }

    private Claims parse(String token, SecretKey key) {
        return Jwts.parser().verifyWith(key).build().parseSignedClaims(token).getPayload();
    }

    @Test
    void generateToken_containsEmailAsSubjectAndRoleClaim() {
        String token = jwtService.generateToken("ravi@shop.com", "VENDOR");

        Claims claims = parse(token, serviceKey());

        assertEquals("ravi@shop.com", claims.getSubject());
        assertEquals("VENDOR", claims.get("role", String.class));
    }

    @Test
    void generateToken_expiresInAboutOneHour() {
        String token = jwtService.generateToken("ravi@shop.com", "CUSTOMER");

        Claims claims = parse(token, serviceKey());
        Date now = new Date();

        assertTrue(claims.getExpiration().after(now));
        assertTrue(claims.getExpiration().before(new Date(now.getTime() + 61L * 60 * 1000)));
    }

    @Test
    void tamperedToken_isRejected() {
        String token = jwtService.generateToken("ravi@shop.com", "CUSTOMER");
        String[] parts = token.split("\\.");

        String payload = parts[1];
        char flipped = payload.charAt(5) == 'A' ? 'B' : 'A';
        String tamperedPayload = payload.substring(0, 5) + flipped + payload.substring(6);
        String tamperedToken = parts[0] + "." + tamperedPayload + "." + parts[2];

        assertThrows(JwtException.class, () -> parse(tamperedToken, serviceKey()));
    }

    @Test
    void tokenVerifiedWithDifferentKey_isRejected() {
        String token = jwtService.generateToken("ravi@shop.com", "CUSTOMER");
        SecretKey otherKey = Jwts.SIG.HS256.key().build();

        assertThrows(JwtException.class, () -> parse(token, otherKey));
    }
}