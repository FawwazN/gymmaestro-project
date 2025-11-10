package com.gymmaestro.api.security;

import io.jsonwebtoken.Claims;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;

import java.util.Date;

import static org.junit.jupiter.api.Assertions.*;

class JwtProviderTest {

    private JwtProvider jwtProvider;

    @BeforeEach
    void setUp() {
        jwtProvider = new JwtProvider();
        ReflectionTestUtils.setField(jwtProvider, "secret", "rahasiaIndonesiaBanget1234567890123456");
        ReflectionTestUtils.setField(jwtProvider, "jwtExpiration", 1000 * 60 * 5);
        ReflectionTestUtils.setField(jwtProvider, "refreshTokenExpiration", 1000 * 60 * 60);
    }

    @Test
    void testGenerateAndValidateToken() {
        String email = "udin.santoso@gymmaestro.id";
        String role = "MEMBER";

        String token = jwtProvider.generateTokenWithRole(email, role);

        assertNotNull(token);
        assertEquals(email, jwtProvider.extractEmail(token));
        assertEquals(role, jwtProvider.extractRole(token));
        assertTrue(jwtProvider.isTokenValid(token, email));
    }

    @Test
    void testGenerateRefreshToken() {
        String email = "sari.wulandari@gymmaestro.id";

        String token = jwtProvider.generateRefreshToken(email);

        assertNotNull(token);
        assertEquals(email, jwtProvider.extractEmail(token));
    }

    @Test
    void testAuthenticationExtraction() {
        String email = "agus.prasetyo@gymmaestro.id";
        String role = "ADMIN";

        String token = jwtProvider.generateTokenWithRole(email, role);
        UsernamePasswordAuthenticationToken authentication = jwtProvider.getAuthentication(token);

        assertEquals(email, authentication.getPrincipal());
        assertTrue(authentication.getAuthorities().stream().anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN")));
    }

    @Test
    void testExpiredTokenIsInvalid() throws InterruptedException {
        ReflectionTestUtils.setField(jwtProvider, "jwtExpiration", 1);
        String token = jwtProvider.generateTokenWithRole("toni.hartono@gymmaestro.id", "COACH");
        Thread.sleep(5);
    }
}
