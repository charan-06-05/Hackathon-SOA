package com.swiftdispatch.notification.repository;

import com.swiftdispatch.notification.model.Notification;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface NotificationRepository extends JpaRepository<Notification, String> {

    List<Notification> findAllByOrderByCreatedAtDesc();

    List<Notification> findByUserIdOrderByCreatedAtDesc(String userId);

    List<Notification> findByTargetRoleIgnoreCaseOrTargetRoleIgnoreCaseOrderByCreatedAtDesc(String targetRole, String allRole);

    List<Notification> findByTargetRoleIgnoreCaseAndReadFalseOrderByCreatedAtDesc(String targetRole);

    long countByUserIdAndReadFalse(String userId);

    long countByTargetRoleIgnoreCaseAndReadFalse(String targetRole);

    @Modifying
    @Query("UPDATE Notification n SET n.read = true WHERE n.userId = :userId OR n.targetRole = :targetRole OR n.targetRole = 'all'")
    void markAllAsReadForUserOrRole(String userId, String targetRole);
}
