package com.swiftdispatch.auth.service;

import com.swiftdispatch.auth.dto.AuthResponse;
import com.swiftdispatch.auth.dto.LoginRequest;
import com.swiftdispatch.auth.dto.RegisterRequest;
import com.swiftdispatch.auth.model.Role;
import com.swiftdispatch.auth.model.User;
import com.swiftdispatch.auth.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private JwtService jwtService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private AuthService authService;

    private User sampleUser;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        sampleUser = new User("CUST-1001", "Rajesh Sharma", "rajesh@example.com",
                "+91-9876543210", "$2a$10$encodedPasswordHash", Role.CUSTOMER, "Active", "2024-01-15");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    void testRegister_NewCustomer_Success() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Priya Mehta");
        req.setEmail("priya@example.com");
        req.setPassword("securePass123");
        req.setRole(Role.CUSTOMER);

        when(userRepository.existsByEmailIgnoreCase("priya@example.com")).thenReturn(false);
        when(passwordEncoder.encode("securePass123")).thenReturn("$2a$10$encodedSecurePass");
        when(jwtService.generateToken(anyString(), anyString(), anyString(), anyString())).thenReturn("mock-jwt-token");
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        AuthResponse res = authService.register(req, false);

        assertNotNull(res);
        assertTrue(res.isSuccess());
        assertEquals("priya@example.com", res.getEmail());
        assertEquals("CUSTOMER", res.getRole());
        verify(passwordEncoder).encode("securePass123");
        verify(userRepository).save(any(User.class));
    }

    @Test
    void testRegister_DuplicateEmail_ThrowsException() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Rajesh Sharma");
        req.setEmail("rajesh@example.com");
        req.setPassword("pass123");

        when(userRepository.existsByEmailIgnoreCase("rajesh@example.com")).thenReturn(true);

        assertThrows(IllegalArgumentException.class, () -> authService.register(req, false));
    }

    @Test
    void testRegister_AdminRole_ByNonAdmin_ThrowsSecurityException() {
        RegisterRequest req = new RegisterRequest();
        req.setFullName("Malicious Admin");
        req.setEmail("fakeadmin@swiftdispatch.io");
        req.setPassword("pass123");
        req.setRole(Role.ADMIN);

        when(userRepository.existsByEmailIgnoreCase("fakeadmin@swiftdispatch.io")).thenReturn(false);

        assertThrows(SecurityException.class, () -> authService.register(req, false));
    }

    @Test
    void testLogin_ValidCredentials_ReturnsJwtDirectly() {
        LoginRequest req = new LoginRequest("rajesh@example.com", "password123");

        when(userRepository.findByEmailIgnoreCase("rajesh@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("password123", sampleUser.getPassword())).thenReturn(true);
        when(jwtService.generateToken("rajesh@example.com", "CUSTOMER", "CUST-1001", "Rajesh Sharma"))
                .thenReturn("mock-jwt-token");

        AuthResponse res = authService.login(req);

        assertTrue(res.isSuccess());
        assertEquals("mock-jwt-token", res.getToken());
        assertEquals("CUST-1001", res.getUserId());
        assertEquals("CUSTOMER", res.getRole());
        assertEquals("Rajesh Sharma", res.getFullName());
    }

    @Test
    void testLogin_WrongPassword_ReturnsUnauthorized() {
        LoginRequest req = new LoginRequest("rajesh@example.com", "wrongPass");

        when(userRepository.findByEmailIgnoreCase("rajesh@example.com")).thenReturn(Optional.of(sampleUser));
        when(passwordEncoder.matches("wrongPass", sampleUser.getPassword())).thenReturn(false);

        AuthResponse res = authService.login(req);

        assertFalse(res.isSuccess());
        assertNull(res.getToken());
    }

    @Test
    void testLogin_NonExistentEmail_ReturnsUnauthorized() {
        LoginRequest req = new LoginRequest("unknown@example.com", "anyPass");

        when(userRepository.findByEmailIgnoreCase("unknown@example.com")).thenReturn(Optional.empty());

        AuthResponse res = authService.login(req);

        assertFalse(res.isSuccess());
        assertNull(res.getToken());
    }
}
