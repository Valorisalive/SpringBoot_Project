package com.example.peertutoring.service;

import com.example.peertutoring.domain.RequestStatus;
import com.example.peertutoring.dto.CreateSessionRequestDto;
import com.example.peertutoring.dto.SessionRequestResponse;
import com.example.peertutoring.repository.SessionRequestRepository;
import com.example.peertutoring.repository.TimeSlotRepository;
import com.example.peertutoring.security.AuthenticatedUser;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

/**
 * SKELETON: signatures, transaction boundaries and the implementation plan are in place;
 * bodies are left for the next iteration.
 */
@Service
@RequiredArgsConstructor
@Transactional
public class SessionRequestServiceImpl implements SessionRequestService {

    private final SessionRequestRepository requests;
    private final TimeSlotRepository slots;
    // TODO: NotificationService notifications;  AccountRepository accounts;

    @Override
    public SessionRequestResponse create(AuthenticatedUser learner, CreateSessionRequestDto dto) {
        // TODO: load slot (404), reject startTime <= now (400), reject learner overlap via
        //       requests.existsLearnerOverlap(PENDING, CONFIRMED) (409), save PENDING request.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    @Transactional(readOnly = true)
    public SessionRequestResponse get(AuthenticatedUser caller, Long requestId) {
        // TODO: load (404); caller must be request.learner or request.slot.tutor.account (403).
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    @Transactional(readOnly = true)
    public Page<SessionRequestResponse> history(AuthenticatedUser caller, RequestStatus status, Pageable pageable) {
        // TODO: LEARNER -> requests.findForLearner, TUTOR -> requests.findForTutor, map with SessionRequestResponse::from.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public SessionRequestResponse accept(AuthenticatedUser tutor, Long requestId) {
        // TODO: 1. load request (404)
        //       2. ownership: request.slot.tutor.account.id == tutor.accountId() else 403
        //       3. slots.findByIdForUpdate(slotId)  <- serializes concurrent accepts
        //       4. re-read status; must canTransitionTo(CONFIRMED) else 409
        //       5. requests.existsBySlotIdAndStatus(slotId, CONFIRMED) -> 409 "slot already booked"
        //       6. learner overlap check against CONFIRMED (409)
        //       7. set CONFIRMED + decidedAt, notify learner
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public SessionRequestResponse decline(AuthenticatedUser tutor, Long requestId) {
        // TODO: ownership (403), PENDING -> DECLINED (409 otherwise), decidedAt, notify learner.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public SessionRequestResponse cancel(AuthenticatedUser caller, Long requestId) {
        // TODO: participant check (403), session must not have started (409), PENDING|CONFIRMED -> CANCELLED,
        //       notify the other participant. Cancelled rows no longer count as CONFIRMED, so the slot is free.
        throw new UnsupportedOperationException("TODO");
    }

    @Override
    public SessionRequestResponse complete(AuthenticatedUser tutor, Long requestId) {
        // TODO: ownership (403), CONFIRMED -> COMPLETED (409), session must have started, completedAt.
        throw new UnsupportedOperationException("TODO");
    }
}
