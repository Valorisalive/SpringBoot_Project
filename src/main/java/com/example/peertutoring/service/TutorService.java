package com.example.peertutoring.service;

import com.example.peertutoring.dto.TutorProfileRequest;
import com.example.peertutoring.dto.TutorProfileResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface TutorService {

    /** Directory search. subject is matched case-insensitively; availableOnly keeps tutors with a future, unbooked slot. */
    Page<TutorProfileResponse> search(String subject, boolean availableOnly, Pageable pageable);

    /** 404 if the profile does not exist. */
    TutorProfileResponse get(Long tutorProfileId);

    /** Creates or updates the caller's own profile; caller identity comes from the JWT, never from the body. */
    TutorProfileResponse upsertMine(AuthenticatedUser tutor, TutorProfileRequest request);
}
