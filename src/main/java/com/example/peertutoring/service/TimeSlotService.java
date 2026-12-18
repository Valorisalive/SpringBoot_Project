package com.example.peertutoring.service;

import com.example.peertutoring.dto.TimeSlotRequest;
import com.example.peertutoring.dto.TimeSlotResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TimeSlotService {

    /** Publishes a slot for the caller. 400 if end is not after start or start is in the past, 409 if it overlaps an existing slot of the same tutor. */
    TimeSlotResponse publish(AuthenticatedUser tutor, TimeSlotRequest request);

    /** The caller's own slots, booked or not. */
    Page<TimeSlotResponse> listMine(AuthenticatedUser tutor, Pageable pageable);

    /** Slots of any tutor for browsing; openOnly keeps future slots with no CONFIRMED request. */
    Page<TimeSlotResponse> listForTutor(Long tutorProfileId, boolean openOnly, Pageable pageable);

    /** Deletes the caller's own slot. 403 if not the owner, 409 if a CONFIRMED session exists on it. */
    void delete(AuthenticatedUser tutor, Long slotId);
}
