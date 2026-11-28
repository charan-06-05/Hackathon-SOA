package com.swiftdispatch.notification.service;

import com.swiftdispatch.notification.dto.CreateNotificationRequest;
import com.swiftdispatch.notification.dto.NotificationResponse;
import com.swiftdispatch.notification.model.Notification;
import com.swiftdispatch.notification.repository.NotificationRepository;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.MockitoAnnotations;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Collections;
import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class NotificationServiceTest {

    @Mock
    private NotificationRepository notificationRepository;

    @InjectMocks
    private NotificationService notificationService;

    private Notification sampleNotification;
    private AutoCloseable closeable;

    @BeforeEach
    void setUp() {
        closeable = MockitoAnnotations.openMocks(this);
        sampleNotification = new Notification();
        sampleNotification.setId("notif-101");
        sampleNotification.setTitle("Out for Delivery: SWD-8942-IN");
        sampleNotification.setMessage("Your shipment is arriving today.");
        sampleNotification.setType("status_update");
        sampleNotification.setTargetRole("customer");
        sampleNotification.setRelatedTrackingId("SWD-8942-IN");
        sampleNotification.setUserId("CUST-1001");
        sampleNotification.setRead(false);
        sampleNotification.setTimestamp("10 minutes ago");
    }

    @AfterEach
    void tearDown() throws Exception {
        if (closeable != null) {
            closeable.close();
        }
    }

    @Test
    void testCreateNotification_Success() {
        CreateNotificationRequest req = new CreateNotificationRequest();
        req.setTitle("Shipment Delivered");
        req.setMessage("Your package has been delivered.");
        req.setType("status_update");
        req.setTargetRole("customer");
        req.setRelatedTrackingId("SWD-8942-IN");
        req.setUserId("CUST-1001");

        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        NotificationResponse res = notificationService.createNotification(req);

        assertNotNull(res);
        assertEquals("Shipment Delivered", res.getTitle());
        assertFalse(res.isRead());
        verify(notificationRepository).save(any(Notification.class));
    }

    @Test
    void testGetNotifications_ByRole_Success() {
        when(notificationRepository.findByTargetRoleIgnoreCaseOrTargetRoleIgnoreCaseOrderByCreatedAtDesc("customer", "all"))
                .thenReturn(Collections.singletonList(sampleNotification));

        List<NotificationResponse> list = notificationService.getNotifications("customer", null, false);

        assertNotNull(list);
        assertEquals(1, list.size());
        assertEquals("Out for Delivery: SWD-8942-IN", list.get(0).getTitle());
    }

    @Test
    void testMarkAsRead_Success() {
        when(notificationRepository.findById("notif-101")).thenReturn(Optional.of(sampleNotification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        NotificationResponse res = notificationService.markAsRead("notif-101");

        assertNotNull(res);
        assertTrue(res.isRead());
        verify(notificationRepository).save(sampleNotification);
    }

    @Test
    void testGetUnreadCount_Success() {
        when(notificationRepository.countByUserIdAndReadFalse("CUST-1001")).thenReturn(3L);

        long count = notificationService.getUnreadCount("CUST-1001", null);

        assertEquals(3L, count);
    }

    @Test
    void testMarkAsRead_NotFound() {
        when(notificationRepository.findById("invalid-id")).thenReturn(Optional.empty());

        assertThrows(IllegalArgumentException.class, () -> notificationService.markAsRead("invalid-id"));
    }

    @Test
    void testDeleteNotification_Success() {
        when(notificationRepository.existsById("notif-101")).thenReturn(true);
        doNothing().when(notificationRepository).deleteById("notif-101");

        assertDoesNotThrow(() -> notificationService.deleteNotification("notif-101"));
        verify(notificationRepository).deleteById("notif-101");
    }

    @Test
    void testDeleteNotification_NotFound() {
        when(notificationRepository.existsById("non-existent")).thenReturn(false);

        assertThrows(IllegalArgumentException.class, () -> notificationService.deleteNotification("non-existent"));
        verify(notificationRepository, never()).deleteById(anyString());
    }

    @Test
    void testMarkAllAsRead_Success() {
        when(notificationRepository.findByUserIdOrderByCreatedAtDesc("CUST-1001"))
                .thenReturn(Collections.singletonList(sampleNotification));
        when(notificationRepository.save(any(Notification.class))).thenAnswer(i -> i.getArgument(0));

        assertDoesNotThrow(() -> notificationService.markAllAsRead("CUST-1001", null));
        assertTrue(sampleNotification.isRead());
    }
}
