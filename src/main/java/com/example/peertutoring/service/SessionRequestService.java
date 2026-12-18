package com.example.peertutoring.service;

import com.example.peertutoring.domain.RequestStatus;
import com.example.peertutoring.dto.CreateSessionRequestDto;
import com.example.peertutoring.dto.SessionRequestResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

/**
 * Business rules live here; the controller only maps HTTP to these calls.
 * Every method receives the caller so ownership can be checked against the database record.
 */
public interface SessionRequestService {

    /** Learner requests a future slot. 404 unknown slot, 400 slot in the past, 409 learner overlap. */
    SessionRequestResponse create(AuthenticatedUser learner, CreateSessionRequestDto dto);

    /** Participant (learner or owning tutor) reads one request. 403 for anyone else. */
    SessionRequestResponse get(AuthenticatedUser caller, Long requestId);

    /** Caller's own history: learner sees their requests, tutor sees requests on their slots. */
    Page<SessionRequestResponse> history(AuthenticatedUser caller, RequestStatus status, Pageable pageable);

    /**
     * Owning tutor accepts. ONE transaction: lock the slot row, verify no other CONFIRMED request exists
     * for it, check learner overlap, set CONFIRMED, notify the learner.
     * 403 not the owner, 409 slot already confirmed / bad transition.
     */
    SessionRequestResponse accept(AuthenticatedUser tutor, Long requestId);

    /** Owning tutor declines a PENDING request and the learner is notified. */
    SessionRequestResponse decline(AuthenticatedUser tutor, Long requestId);

    /** Either participant cancels a PENDING or CONFIRMED session that has not started; frees the slot. */
    SessionRequestResponse cancel(AuthenticatedUser caller, Long requestId);

    /** Owning tutor marks a CONFIRMED session COMPLETED after it has started. */
    SessionRequestResponse complete(AuthenticatedUser tutor, Long requestId);
}
