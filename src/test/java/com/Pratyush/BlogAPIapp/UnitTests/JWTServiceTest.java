package com.Pratyush.BlogAPIapp.UnitTests;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;

import java.util.Collections;

import static org.junit.jupiter.api.Assertions.*;

class JWTServiceTest {

    private JWTService jwtService;

    @BeforeEach
    void setUp() {
        jwtService = new JWTService();
        jwtService.key = "MzJieXRlc2VjdXJla2V5Zm9yamF3dGdlbmVyYXRpb24xMjM0";
    }

    @Test
    void testGenerateAndExtractToken() {
        String username = "testUser";
        String token = jwtService.generateToken(username);

        assertNotNull(token);
        assertEquals(username, jwtService.extractUserName(token));
    }

    @Test
    void testValidateToken() {
        String username = "testUser";
        UserDetails userDetails = new User(username, "password", Collections.emptyList());

        String token = jwtService.generateToken(username);

        assertTrue(jwtService.validateToken(token, userDetails));
    }

    @Test
    void testInvalidToken() {
        String username = "testUser";
        UserDetails userDetails = new User(username, "password", Collections.emptyList());

        // Generate token for another user
        String token = jwtService.generateToken("otherUser");

        assertFalse(jwtService.validateToken(token, userDetails));
    }
}
