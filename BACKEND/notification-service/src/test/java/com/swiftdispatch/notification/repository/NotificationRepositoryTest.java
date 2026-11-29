package com.swiftdispatch.notification.repository;

import com.swiftdispatch.notification.model.Notification;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.orm.jpa.DataJpaTest;
import org.springframework.test.context.ActiveProfiles;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

@DataJpaTest
@ActiveProfiles("test")
@DisplayName("NotificationRepository JPA Tests")
class NotificationRepositoryTest {

    @Autowired
    private NotificationRepository notificationRepository;

    private Notification createNotification(String id, String userId, String role, boolean read) {
        Notification n = new Notification();
        n.setId(id);
        n.setUserId(userId);
        n.setTargetRole(role);
        n.setTitle("Shipment Update");
        n.setMessage("Your package status changed");
        n.setType("status_update");
        n.setRead(read);
        n.setTimestamp("Just now");
        n.setCreatedAt(java.time.Instant.now());
        return n;
    }

    @Test
    @DisplayName("Find notifications by user ID ordered by creation time")
    void testFindByUserIdOrderByCreatedAtDesc() {
        Notification n1 = createNotification("notif-r-1", "CUST-1001", "customer", false);
        Notification n2 = createNotification("notif-r-2", "CUST-1001", "customer", true);
        notificationRepository.saveAll(List.of(n1, n2));

        List<Notification> list = notificationRepository.findByUserIdOrderByCreatedAtDesc("CUST-1001");
        assertThat(list).hasSize(2);
    }

    @Test
    @DisplayName("Count unread notifications for a user")
    void testCountByUserIdAndReadFalse() {
        Notification n1 = createNotification("notif-r-3", "CUST-2002", "customer", false);
        Notification n2 = createNotification("notif-r-4", "CUST-2002", "customer", false);
        Notification n3 = createNotification("notif-r-5", "CUST-2002", "customer", true);
        notificationRepository.saveAll(List.of(n1, n2, n3));

        long unread = notificationRepository.countByUserIdAndReadFalse("CUST-2002");
        assertThat(unread).isEqualTo(2L);
    }

    @Test
    @DisplayName("Find notifications by target role")
    void testFindByTargetRole() {
        Notification n = createNotification("notif-r-6", null, "courier", false);
        notificationRepository.save(n);

        List<Notification> list = notificationRepository.findByTargetRoleIgnoreCaseOrTargetRoleIgnoreCaseOrderByCreatedAtDesc("courier", "all");
        assertThat(list).isNotEmpty();
    }
}
