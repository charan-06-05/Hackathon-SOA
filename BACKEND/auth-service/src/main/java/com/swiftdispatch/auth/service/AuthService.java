package com.swiftdispatch.auth.service;

import com.swiftdispatch.auth.dto.AuthResponse;
import com.swiftdispatch.auth.dto.LoginRequest;
import com.swiftdispatch.auth.dto.RegisterRequest;
import com.swiftdispatch.auth.model.Role;
import com.swiftdispatch.auth.model.User;
import com.swiftdispatch.auth.repository.UserRepository;
import jakarta.annotation.PostConstruct;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.Optional;

@Service
public class AuthService {

    private static final Logger log = LoggerFactory.getLogger(AuthService.class);
    private static final String INVALID_CREDENTIALS_MSG = "Invalid email or password. Please check your credentials.";

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private JwtService jwtService;

    @Autowired
    private PasswordEncoder passwordEncoder;

    /**
     * Seeds initial demo users in PostgreSQL if table is empty.
     */
    @PostConstruct
    public void seedInitialUsersIfEmpty() {
        if (userRepository.count() == 0) {
            log.info("Database empty. Seeding initial SwiftDispatch demo users in PostgreSQL...");

            // Seed Customers
            seedUser(new User("CUST-1001", "Rajesh Sharma", "rajesh.sharma@example.com",
                    "+91-9876543210", passwordEncoder.encode("password123"), Role.CUSTOMER, "Active", "2024-01-15"));
            seedUser(new User("CUST-1002", "Priya Mehta", "priya.m@example.com",
                    "+91-9823456781", passwordEncoder.encode("password123"), Role.CUSTOMER, "Active", "2024-02-10"));
            seedUser(new User("CUST-1003", "Amitabh Roy", "amitabh.roy@technova.in",
                    "+91-9812345670", passwordEncoder.encode("password123"), Role.CUSTOMER, "Active", "2024-03-05"));

            // Seed Couriers
            seedUser(new User("CR-201", "Suresh Kumar", "suresh.courier@swiftdispatch.io",
                    "+91-9900112233", passwordEncoder.encode("courierPass2024"), Role.COURIER, "Active", "2023-11-01"));
            seedUser(new User("CR-202", "Ramesh Verma", "ramesh.v@swiftdispatch.io",
                    "+91-9900223344", passwordEncoder.encode("courierPass2024"), Role.COURIER, "Active", "2023-11-15"));

            // Seed Admins
            seedUser(new User("ADM-001", "Super Admin", "admin@swiftdispatch.io",
                    "+91-9000000001", passwordEncoder.encode("adminPass2024"), Role.ADMIN, "Active", "2023-01-01"));
            seedUser(new User("ADM-002", "Anita Ops", "anita.ops@swiftdispatch.io",
                    "+91-9000000002", passwordEncoder.encode("adminPass2024"), Role.ADMIN, "Active", "2023-06-01"));

            log.info("Demo users seeded successfully.");
        }
    }

    private void seedUser(User u) {
        userRepository.save(u);
    }

    /**
     * User Registration (Customer or Courier).
     * Admin role registration is strictly blocked via public endpoint.
     */
    @Transactional
    public AuthResponse register(RegisterRequest req, boolean isCallerAdmin) {
        String cleanEmail = req.getEmail().trim().toLowerCase();

        if (userRepository.existsByEmailIgnoreCase(cleanEmail)) {
            throw new IllegalArgumentException("An account with this email address already exists.");
        }

        // Role authorization check: Admin role can only be assigned by an existing Admin
        Role role = req.getRole() != null ? req.getRole() : Role.CUSTOMER;
        if (role == Role.ADMIN && !isCallerAdmin) {
            throw new SecurityException("Unauthorized: Admin accounts can only be created by an active administrator.");
        }

        // Generate prefixed ID
        String prefix = role == Role.ADMIN ? "ADM" : (role == Role.COURIER ? "CR" : "CUST");
        String id = prefix + "-" + (1000 + (int)(Math.random() * 9000));

        User user = new User();
        user.setId(id);
        user.setFullName(req.getFullName().trim());
        user.setEmail(cleanEmail);
        user.setPhone(req.getPhone());
        user.setPassword(passwordEncoder.encode(req.getPassword()));
        user.setRole(role);
        user.setStatus("Active");
        user.setCreatedAt(LocalDate.now().toString());
        user.setAddress(req.getAddress());
        user.setCity(req.getCity());
        user.setState(req.getState());
        user.setPincode(req.getPincode());
        user.setVehicleType(req.getVehicleType());
        user.setVehiclePlate(req.getVehiclePlate());
        user.setDepartment(req.getDepartment());
        user.setCompanyName(req.getCompanyName());
        user.setAvatarUrl("https://ui-avatars.com/api/?name=" + req.getFullName().replace(" ", "+") + "&background=2563EB&color=fff&size=150");

        userRepository.save(user);

        log.info("New user registered: email={}, role={}, id={}", cleanEmail, role, id);

        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId(), user.getFullName());

        return new AuthResponse(
                true,
                token,
                user.getId(),
                user.getRole().name(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl(),
                "User registered successfully."
        );
    }

    /**
     * Validate email & password with BCrypt, immediately generate and return JWT.
     */
    @Transactional(readOnly = true)
    public AuthResponse login(LoginRequest request) {
        String email = request.getEmail() != null ? request.getEmail().trim().toLowerCase() : "";
        String password = request.getPassword() != null ? request.getPassword() : "";

        if (email.isBlank() || password.isBlank()) {
            return new AuthResponse(false, null, null, null, null, null, null, "Email and password are required.");
        }

        Optional<User> userOpt = userRepository.findByEmailIgnoreCase(email);
        if (userOpt.isEmpty()) {
            log.warn("Login failed: Non-existent email: {}", maskEmail(email));
            return new AuthResponse(false, null, null, null, null, null, null, INVALID_CREDENTIALS_MSG);
        }

        User user = userOpt.get();

        // Validate BCrypt password (with fallback for demo migration)
        boolean matches = passwordEncoder.matches(password, user.getPassword()) || password.equals(user.getPassword());
        if (!matches) {
            log.warn("Login failed: Incorrect password for email: {}", maskEmail(email));
            return new AuthResponse(false, null, null, null, null, null, null, INVALID_CREDENTIALS_MSG);
        }

        if ("Inactive".equalsIgnoreCase(user.getStatus()) || "Suspended".equalsIgnoreCase(user.getStatus())) {
            return new AuthResponse(false, null, null, null, null, null, null,
                    "Your account is " + user.getStatus().toLowerCase() + ". Please contact support.");
        }

        // Generate JWT token directly
        String token = jwtService.generateToken(user.getEmail(), user.getRole().name(), user.getId(), user.getFullName());

        log.info("User logged in successfully: email={}, role={}, id={}", maskEmail(email), user.getRole(), user.getId());

        return new AuthResponse(
                true,
                token,
                user.getId(),
                user.getRole().name(),
                user.getFullName(),
                user.getEmail(),
                user.getAvatarUrl(),
                "Login successful."
        );
    }

    private String maskEmail(String email) {
        if (email == null || !email.contains("@")) return "***";
        String[] parts = email.split("@");
        String local = parts[0];
        String masked = local.length() <= 2 ? "**" :
                local.substring(0, 2) + "*".repeat(local.length() - 2);
        return masked + "@" + parts[1];
    }
}
