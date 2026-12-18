package com.example.peertutoring.controller;

import com.example.peertutoring.dto.TutorProfileRequest;
import com.example.peertutoring.dto.TutorProfileResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import com.example.peertutoring.service.TutorService;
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
import org.springframework.data.web.PageableDefault;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

/**
 * Tutor directory and own-profile management.
 * Role permissions are declared here; the profile being edited is always the caller's own
 * (resolved from the JWT in the service), so there is no id in the PUT path to tamper with.
 *
 * Status codes: 400 validation, 401 missing JWT, 403 wrong role, 404 unknown tutor.
 */
@RestController
@RequestMapping("/api/tutors")
@RequiredArgsConstructor
@Tag(name = "Tutors", description = "Tutor directory and profile management")
@SecurityRequirement(name = "bearerAuth")
public class TutorController {

    private final TutorService service;

    @GetMapping
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Search the tutor directory",
            description = "Filter by subject name and, optionally, only tutors with an open future slot.")
    public Page<TutorProfileResponse> search(
            @Parameter(description = "Subject name, e.g. Java") @RequestParam(required = false) String subject,
            @Parameter(description = "Only tutors with at least one open future slot")
            @RequestParam(defaultValue = "false") boolean availableOnly,
            @PageableDefault(size = 20) Pageable pageable) {
        return service.search(subject, availableOnly, pageable);
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Open a tutor profile")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "The profile"),
            @ApiResponse(responseCode = "404", description = "Tutor not found")
    })
    public TutorProfileResponse get(@PathVariable Long id) {
        return service.get(id);
    }

    @PutMapping("/me")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Create or update my own profile (tutor)",
            description = "Replaces bio and the list of subjects.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Profile saved"),
            @ApiResponse(responseCode = "400", description = "Invalid body"),
            @ApiResponse(responseCode = "403", description = "Caller is not a tutor")
    })
    public TutorProfileResponse upsertMine(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody TutorProfileRequest body) {
        return service.upsertMine(caller, body);
    }
}
