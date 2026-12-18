package com.example.peertutoring.repository;

import com.example.peertutoring.domain.RequestStatus;
import com.example.peertutoring.domain.SessionRequest;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.Collection;

public interface SessionRequestRepository extends JpaRepository<SessionRequest, Long> {

    boolean existsBySlotIdAndStatus(Long slotId, RequestStatus status);

    /** Learner-side history, optionally filtered by status. */
    @Query("""
            select r from SessionRequest r
            where r.learner.id = :learnerId
              and (:status is null or r.status = :status)
            """)
    Page<SessionRequest> findForLearner(@Param("learnerId") Long learnerId,
                                        @Param("status") RequestStatus status,
                                        Pageable pageable);

    /** Tutor-side history / inbox, optionally filtered by status. */
    @Query("""
            select r from SessionRequest r
            where r.slot.tutor.account.id = :tutorAccountId
              and (:status is null or r.status = :status)
            """)
    Page<SessionRequest> findForTutor(@Param("tutorAccountId") Long tutorAccountId,
                                      @Param("status") RequestStatus status,
                                      Pageable pageable);

    /** Learner double-booking check: any of the learner's requests in these statuses that overlaps [start, end). */
    @Query("""
            select count(r) > 0 from SessionRequest r
            where r.learner.id = :learnerId
              and r.status in :statuses
              and r.slot.startTime < :end
              and r.slot.endTime > :start
            """)
    boolean existsLearnerOverlap(@Param("learnerId") Long learnerId,
                                 @Param("statuses") Collection<RequestStatus> statuses,
                                 @Param("start") Instant start,
                                 @Param("end") Instant end);
}
