package com.rickbot.healing_backend.security;

import static org.junit.jupiter.api.Assertions.*;

import java.util.Collections;
import java.util.UUID;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.authority.SimpleGrantedAuthority;

import com.rickbot.healing_backend.entity.Doctor;

public class JwtUtilTest {

    private JwtUtil jwtUtil;
    private Doctor doctor;
    private DoctorPrincipal doctorPrincipal;

    @BeforeEach
    void setUp() {
        String testSecret = "ZmM4ZDQ4YzI5ZTg5ZDA2MTU2Y2JlZjYxMzIyZTg2NzY4MTZkNDEyNmY2YjA1ZjU1YzM3NzQ0ZjMwZDQwMjk1Nw==";
        long testExpiration = 3600000; // 1 hour
        jwtUtil = new JwtUtil(testSecret, testExpiration);

        doctor = new Doctor();
        doctor.setId(UUID.randomUUID());
        doctor.setEmail("test@example.com");
        doctor.setName("Dr. Test");

        doctorPrincipal = new DoctorPrincipal(doctor);
    }

    @Test
    void generateToken_ShouldCreateValidToken() {
        String token = jwtUtil.generateToken(doctorPrincipal);

        assertNotNull(token);
        assertTrue(token.length() > 0);
        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_WithValidToken_ShouldReturnTrue() {
        String token = jwtUtil.generateToken(doctorPrincipal);

        assertTrue(jwtUtil.validateToken(token));
    }

    @Test
    void validateToken_WithInvalidToken_ShouldReturnFalse() {
        assertFalse(jwtUtil.validateToken("invalid.token.here"));
    }

    @Test
    void getEmailFromToken_ShouldReturnCorrectEmail() {
        String token = jwtUtil.generateToken(doctorPrincipal);

        String email = jwtUtil.getEmailFromToken(token);

        assertEquals(doctor.getEmail(), email);
    }

    @Test
    void generateToken_ShouldIncludeCorrectClaims() {
        doctorPrincipal = new DoctorPrincipal(doctor) {
            @Override
            public java.util.Collection<? extends org.springframework.security.core.GrantedAuthority> getAuthorities() {
                return Collections.singletonList(new SimpleGrantedAuthority("ROLE_DOCTOR"));
            }
        };

        String token = jwtUtil.generateToken(doctorPrincipal);

        assertNotNull(token);
        assertTrue(jwtUtil.validateToken(token));
        assertEquals(doctor.getEmail(), jwtUtil.getEmailFromToken(token));
    }

    @Test
    void getJwtExpirationMs_ShouldReturnConfiguredValue() {
        long expirationMs = jwtUtil.getJwtExpirationMs();

        assertEquals(3600000, expirationMs);
    }

    @Test
    void validateToken_WithExpiredToken_ShouldReturnFalse() {
        JwtUtil shortExpirationJwtUtil = new JwtUtil(
            "ZmM4ZDQ4YzI5ZTg5ZDA2MTU2Y2JlZjYxMzIyZTg2NzY4MTZkNDEyNmY2YjA1ZjU1YzM3NzQ0ZjMwZDQwMjk1Nw==",
            1 // 1ms expiration
        );
        String token = shortExpirationJwtUtil.generateToken(doctorPrincipal);

        try {
            Thread.sleep(2);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
        }

        assertFalse(shortExpirationJwtUtil.validateToken(token));
    }
}