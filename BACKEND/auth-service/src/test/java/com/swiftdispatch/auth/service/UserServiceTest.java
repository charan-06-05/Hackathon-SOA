package com.swiftdispatch.auth.service;

import com.swiftdispatch.auth.dto.UpdateUserRequest;
import com.swiftdispatch.auth.dto.UserProfileResponse;
import com.swiftdispatch.auth.model.Role;
import com.swiftdispatch.auth.model.User;
import com.swiftdispatch.auth.repository.UserRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("Auth Service UserService Unit Tests")
class UserServiceTest {

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private UserService userService;

    private User sampleUser;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        sampleUser = new User("CUST-1001", "Rajesh Sharma", "rajesh@example.com",
                "+91-9876543210", "$2a$10$encoded", Role.CUSTOMER, "Active", "2024-01-15");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    @DisplayName("Get user profile by email - Success")
    void testGetProfileByEmail_Success() {
        when(userRepository.findByEmailIgnoreCase("rajesh@example.com")).thenReturn(Optional.of(sampleUser));

        UserProfileResponse res = userService.getProfileByEmail("rajesh@example.com");

        assertNotNull(res);
        assertEquals("CUST-1001", res.getId());
        assertEquals("Rajesh Sharma", res.getFullName());
        assertEquals("rajesh@example.com", res.getEmail());
    }

    @Test
    @DisplayName("Get user profile by unknown email - Throws Exception")
    void testGetProfileByEmail_NotFound() {
        when(userRepository.findByEmailIgnoreCase("ghost@example.com")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.getProfileByEmail("ghost@example.com"));
    }

    @Test
    @DisplayName("Get all users - Returns user list")
    void testGetAllUsers() {
        when(userRepository.findAll()).thenReturn(List.of(sampleUser));

        List<UserProfileResponse> users = userService.getAllUsers();

        assertThat(users).hasSize(1);
        assertEquals("rajesh@example.com", users.get(0).getEmail());
    }

    @Test
    @DisplayName("Get user by ID - Success")
    void testGetUserById_Success() {
        when(userRepository.findById("CUST-1001")).thenReturn(Optional.of(sampleUser));

        UserProfileResponse res = userService.getUserById("CUST-1001");

        assertNotNull(res);
        assertEquals("CUST-1001", res.getId());
    }

    @Test
    @DisplayName("Get user by invalid ID - Throws Exception")
    void testGetUserById_NotFound() {
        when(userRepository.findById("INVALID-ID")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> userService.getUserById("INVALID-ID"));
    }

    @Test
    @DisplayName("Update user details - Success")
    void testUpdateUser_Success() {
        UpdateUserRequest req = new UpdateUserRequest();
        req.setFullName("Rajesh S. Updated");
        req.setCity("Mumbai");

        when(userRepository.findById("CUST-1001")).thenReturn(Optional.of(sampleUser));
        when(userRepository.save(any(User.class))).thenAnswer(i -> i.getArgument(0));

        UserProfileResponse updated = userService.updateUser("CUST-1001", req);

        assertNotNull(updated);
        assertEquals("Rajesh S. Updated", updated.getFullName());
        assertEquals("Mumbai", updated.getCity());
        verify(userRepository).save(sampleUser);
    }

    @Test
    @DisplayName("Delete user by ID - Success")
    void testDeleteUser_Success() {
        when(userRepository.existsById("CUST-1001")).thenReturn(true);
        doNothing().when(userRepository).deleteById("CUST-1001");

        assertDoesNotThrow(() -> userService.deleteUser("CUST-1001"));
        verify(userRepository).deleteById("CUST-1001");
    }

    @Test
    @DisplayName("Delete non-existent user - Throws Exception")
    void testDeleteUser_NotFound() {
        when(userRepository.existsById("NON-EXISTENT")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> userService.deleteUser("NON-EXISTENT"));
        verify(userRepository, never()).deleteById(anyString());
    }
}
