package com.example.peertutoring.controller;

import com.example.peertutoring.domain.RequestStatus;
import com.example.peertutoring.dto.CreateSessionRequestDto;
import com.example.peertutoring.dto.SessionRequestResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import com.example.peertutoring.service.SessionRequestService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Session request workflow: request -> decision -> cancel / complete -> history.
 *
 * Two layers of protection:
 *  1. Role permissions, declared here with @PreAuthorize (who may call the endpoint at all).
 *  2. Resource ownership, enforced in {@link SessionRequestService} against the stored record
 *     (a tutor may only decide requests on THEIR slots; only participants see a request).
 *
 * Status codes:
 *  400 validation / bad input     401 missing or invalid JWT     403 wrong role or not the owner
 *  404 unknown id                 409 slot already confirmed, learner overlap, illegal state transition
 */
@RestController
@RequestMapping("/api/session-requests")
@RequiredArgsConstructor
@Tag(name = "Session requests", description = "Request, decide, cancel, complete and review tutoring sessions")
@SecurityRequirement(name = "bearerAuth")
public class SessionRequestController {

    private final SessionRequestService service;

    // ------------------------------------------------------------------ learner

    @PostMapping
    @PreAuthorize("hasRole('LEARNER')")
    @Operation(summary = "Request a future time slot (learner)")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Request created in PENDING status"),
            @ApiResponse(responseCode = "400", description = "Invalid body or slot is in the past"),
            @ApiResponse(responseCode = "403", description = "Caller is not a learner"),
            @ApiResponse(responseCode = "404", description = "Slot not found"),
            @ApiResponse(responseCode = "409", description = "Learner already has an overlapping session")
    })
    public ResponseEntity<SessionRequestResponse> create(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody CreateSessionRequestDto body) {

        SessionRequestResponse created = service.create(caller, body);
        return ResponseEntity.status(HttpStatus.CREATED).body(created);
    }

    // ------------------------------------------------------------------ both participants

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Get one request (participants only)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The request"),
            @ApiResponse(responseCode = "403", description = "Caller is not a participant"),
            @ApiResponse(responseCode = "404", description = "Request not found")
    })
    public SessionRequestResponse get(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.get(caller, id);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Own session history / inbox",
            description = "Learners see requests they made; tutors see requests on their slots. "
                    + "Filter with ?status=PENDING|CONFIRMED|DECLINED|CANCELLED|COMPLETED. "
                    + "Tutors use ?status=PENDING as their inbox.")
    public Page<SessionRequestResponse> history(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Parameter(description = "Optional status filter") @RequestParam(required = false) RequestStatus status,
            @PageableDefault(size = 20, sort = "createdAt", direction = Sort.Direction.DESC) Pageable pageable) {
        return service.history(caller, status, pageable);
    }

    @PostMapping("/{id}/cancel")
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Cancel a pending or confirmed session before it starts (either participant)",
            description = "A cancelled booking frees the slot so it can be requested again.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now CANCELLED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a participant"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Illegal transition or session already started")
    })
    public SessionRequestResponse cancel(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.cancel(caller, id);
    }

    // ------------------------------------------------------------------ tutor

    @PostMapping("/{id}/accept")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Accept a pending request (owning tutor)",
            description = "Availability check and confirmation happen in one transaction under a lock on the slot. "
                    + "If two pending requests for the same slot are accepted concurrently, exactly one succeeds "
                    + "and the other receives 409. The learner receives an in-app notification.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now CONFIRMED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a tutor, or does not own the slot"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Slot already confirmed, learner overlap, or illegal transition")
    })
    public SessionRequestResponse accept(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.accept(caller, id);
    }

    @PostMapping("/{id}/decline")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Decline a pending request (owning tutor)",
            description = "The learner receives an in-app notification.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now DECLINED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a tutor, or does not own the slot"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is not PENDING")
    })
    public SessionRequestResponse decline(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.decline(caller, id);
    }

    @PostMapping("/{id}/complete")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Mark a confirmed session as completed (owning tutor, after it has started)")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Request is now COMPLETED"),
            @ApiResponse(responseCode = "403", description = "Caller is not a tutor, or does not own the slot"),
            @ApiResponse(responseCode = "404", description = "Request not found"),
            @ApiResponse(responseCode = "409", description = "Request is not CONFIRMED, or session has not started")
    })
    public SessionRequestResponse complete(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        return service.complete(caller, id);
    }
}
