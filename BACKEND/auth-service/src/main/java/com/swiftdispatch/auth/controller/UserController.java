package com.swiftdispatch.auth.controller;

import com.swiftdispatch.auth.dto.ApiErrorResponse;
import com.swiftdispatch.auth.dto.UpdateUserRequest;
import com.swiftdispatch.auth.dto.UserProfileResponse;
import com.swiftdispatch.auth.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth/users")
@PreAuthorize("hasRole('ADMIN')")
public class UserController {

    @Autowired
    private UserService userService;

    /**
     * List all registered users (Admin only).
     * GET /api/auth/users
     */
    @GetMapping
    public ResponseEntity<List<UserProfileResponse>> getAllUsers() {
        return ResponseEntity.ok(userService.getAllUsers());
    }

    /**
     * Get user by ID (Admin only).
     * GET /api/auth/users/{id}
     */
    @GetMapping("/{id}")
    public ResponseEntity<?> getUserById(@PathVariable("id") String id) {
        try {
            UserProfileResponse user = userService.getUserById(id);
            return ResponseEntity.ok(user);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ApiErrorResponse(e.getMessage()));
        }
    }

    /**
     * Update user details or status (Admin only).
     * PUT /api/auth/users/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<?> updateUser(@PathVariable("id") String id, @RequestBody UpdateUserRequest request) {
        try {
            UserProfileResponse updated = userService.updateUser(id, request);
            return ResponseEntity.ok(updated);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ApiErrorResponse(e.getMessage()));
        }
    }

    /**
     * Delete user account (Admin only).
     * DELETE /api/auth/users/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteUser(@PathVariable("id") String id) {
        try {
            userService.deleteUser(id);
            return ResponseEntity.ok(Map.of("success", true, "message", "User deleted successfully", "id", id));
        } catch (IllegalArgumentException e) {
            return ResponseEntity.status(404).body(new ApiErrorResponse(e.getMessage()));
        }
    }
}
