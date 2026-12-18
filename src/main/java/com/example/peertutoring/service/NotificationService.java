package com.example.peertutoring.service;

import com.example.peertutoring.dto.NotificationResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface NotificationService {

    /** The caller's own notifications, newest first. */
    Page<NotificationResponse> listMine(AuthenticatedUser caller, boolean unreadOnly, Pageable pageable);

    long unreadCount(AuthenticatedUser caller);

    /** 403 if the notification belongs to someone else, 404 if unknown. */
    NotificationResponse markRead(AuthenticatedUser caller, Long notificationId);

    void markAllRead(AuthenticatedUser caller);

    // Used internally by SessionRequestServiceImpl, not exposed over HTTP:
    // void notify(Long recipientAccountId, String message, Long sessionRequestId);
}
