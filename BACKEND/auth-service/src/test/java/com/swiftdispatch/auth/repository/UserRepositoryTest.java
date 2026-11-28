package com.swiftdispatch.auth.repository;

import com.swiftdispatch.auth.model.Role;
import com.swiftdispatch.auth.model.User;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("UserRepository JPA Repository Tests")
class UserRepositoryTest {

    @Autowired
    private UserRepository userRepository;

    @Test
    @DisplayName("Persist user and find by email ignoring case")
    void shouldSaveAndFindByEmailIgnoreCase() {
        User u = new User("CUST-9901", "Ananya Sen", "ananya.sen@example.com",
                "+91-9988776611", "$2a$10$hashVal", Role.CUSTOMER, "Active", "2026-11-28");
        userRepository.save(u);

        Optional<User> found = userRepository.findByEmailIgnoreCase("ANANYA.SEN@EXAMPLE.COM");
        assertThat(found).isPresent();
        assertThat(found.get().getFullName()).isEqualTo("Ananya Sen");
        assertThat(found.get().getRole()).isEqualTo(Role.CUSTOMER);
    }

    @Test
    @DisplayName("Verify existsByEmailIgnoreCase returns true for saved user")
    void shouldCheckEmailExistenceIgnoreCase() {
        User u = new User("CUST-9902", "Karan Johar", "karan.j@example.com",
                "+91-9988776622", "$2a$10$hashVal", Role.CUSTOMER, "Active", "2026-11-28");
        userRepository.save(u);

        boolean exists = userRepository.existsByEmailIgnoreCase("KARAN.J@EXAMPLE.COM");
        assertThat(exists).isTrue();

        boolean notExists = userRepository.existsByEmailIgnoreCase("nobody@example.com");
        assertThat(notExists).isFalse();
    }
}
