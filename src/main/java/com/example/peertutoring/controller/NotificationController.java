package com.example.peertutoring.controller;

import com.example.peertutoring.dto.NotificationResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import com.example.peertutoring.service.NotificationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * In-app notifications. Notifications are created by the workflow (e.g. when a tutor accepts or
 * declines a request), never directly over HTTP. Users only ever see their own.
 *
 * Status codes: 401 missing JWT, 403 notification belongs to someone else, 404 unknown id.
 */
@RestController
@RequestMapping("/api/notifications")
@RequiredArgsConstructor
@Tag(name = "Notifications", description = "In-app notifications")
@SecurityRequirement(name = "bearerAuth")
@PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
public class NotificationController {

    private final NotificationService service;

    @GetMapping
    @Operation(summary = "List my notifications, newest first")
    public Page<NotificationResponse> list(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @RequestParam(defaultValue = "false") boolean unreadOnly,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.listMine(caller, unreadOnly, pageable);
    }

    @GetMapping("/unread-count")
    @Operation(summary = "Number of my unread notifications")
    public long unreadCount(@AuthenticationPrincipal AuthenticatedUser caller) {
        return service.unreadCount(caller);
    }

    @PostMapping("/{id}/read")
    @Operation(summary = "Mark one notification as read")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Marked as read"),
            @ApiResponse(responseCode = "403", description = "Notification belongs to someone else"),
            @ApiResponse(responseCode = "404", description = "Notification not found")
    })
    public NotificationResponse markRead(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.markRead(caller, id);
    }

    @PostMapping("/read-all")
    @Operation(summary = "Mark all my notifications as read")
    public ResponseEntity<Void> markAllRead(@AuthenticationPrincipal AuthenticatedUser caller) {
        service.markAllRead(caller);
        return ResponseEntity.noContent().build();
    }
}
