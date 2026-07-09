package com.medicinelocator.notificationservice.application.service;

import com.medicinelocator.notificationservice.domain.model.Notification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

/**
 * Application-layer persistence port for notifications.
 * Implemented by the infrastructure persistence adapter.
 */
public interface NotificationService {

    Notification save(Notification notification);

    Optional<Notification> findByIdAndRecipientId(UUID id, UUID recipientId);

    Page<Notification> findByRecipient(UUID recipientId, boolean unreadOnly, Pageable pageable);

    long countUnread(UUID recipientId);

    /**
     * Marks every unread notification for the recipient as read.
     *
     * @return the number of notifications that were updated
     */
    int markAllAsRead(UUID recipientId);
}
