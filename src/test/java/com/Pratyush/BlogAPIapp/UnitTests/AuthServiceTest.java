package com.Pratyush.BlogAPIapp.UnitTests;

import com.Pratyush.BlogAPIapp.DTO.AuthResponse;
import com.Pratyush.BlogAPIapp.Model.Users;
import com.Pratyush.BlogAPIapp.Repo.UsersRepo;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class AuthServiceTest {

    @Mock
    private UsersRepo usersRepo;

    @Mock
    private AuthenticationManager authManager;

    @Mock
    private JWTService jwtService;

    @Mock
    private BCryptPasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    @BeforeEach
    void setUp() {
        MockitoAnnotations.openMocks(this);
    }

    @Test
    void testRegister_NewUser_Success() {
        Users user = new Users();
        user.setUsername("testUser");
        user.setPassword("plainPass");

        when(usersRepo.findByUsername("testUser")).thenReturn(null);
        when(passwordEncoder.encode("plainPass")).thenReturn("hashedPass");
        when(usersRepo.save(any(Users.class))).thenReturn(user);

        Authentication authentication = mock(Authentication.class);
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(jwtService.generateToken("testUser")).thenReturn("jwt-token");

        ResponseEntity<?> response = authService.register(user);

        assertEquals(201, response.getStatusCodeValue());
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertNotNull(authResponse);
        assertEquals("testUser", authResponse.getUsername());
        assertEquals("jwt-token", authResponse.getJwtToken());
    }

    @Test
    void testRegister_UserAlreadyExists() {
        Users user = new Users();
        user.setUsername("existingUser");
        user.setPassword("anyPass");

        when(usersRepo.findByUsername("existingUser")).thenReturn(user);

        ResponseEntity<?> response = authService.register(user);

        assertEquals(409, response.getStatusCodeValue());
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertNotNull(authResponse);
        assertEquals("existingUser", authResponse.getUsername());
        assertEquals("Username already exists", authResponse.getJwtToken());
    }

    @Test
    void testLogin_Success() {
        Authentication authentication = mock(Authentication.class);
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(true);
        when(jwtService.generateToken("testUser")).thenReturn("jwt-token");

        ResponseEntity<?> response = authService.login("testUser", "plainPass");

        assertEquals(200, response.getStatusCodeValue());
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertNotNull(authResponse);
        assertEquals("testUser", authResponse.getUsername());
        assertEquals("jwt-token", authResponse.getJwtToken());
    }

    @Test
    void testLogin_Failure() {
        Authentication authentication = mock(Authentication.class);
        when(authManager.authenticate(any(UsernamePasswordAuthenticationToken.class))).thenReturn(authentication);
        when(authentication.isAuthenticated()).thenReturn(false);

        ResponseEntity<?> response = authService.login("testUser", "wrongPass");

        assertEquals(403, response.getStatusCodeValue());
        AuthResponse authResponse = (AuthResponse) response.getBody();
        assertNotNull(authResponse);
        assertEquals("testUser", authResponse.getUsername());
        assertEquals("Failed to login", authResponse.getJwtToken());
    }
}
