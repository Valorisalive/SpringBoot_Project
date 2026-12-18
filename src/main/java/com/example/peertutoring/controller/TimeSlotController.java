package com.example.peertutoring.controller;

import com.example.peertutoring.dto.TimeSlotRequest;
import com.example.peertutoring.dto.TimeSlotResponse;
import com.example.peertutoring.security.AuthenticatedUser;
import com.example.peertutoring.service.TimeSlotService;
import io.swagger.v3.oas.annotations.Operation;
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
 * Tutors publish and remove their own availability; learners browse it.
 *
 * Role permissions are declared here; ownership (a tutor may only delete THEIR slot) and the
 * no-overlap rule are enforced in {@link TimeSlotService}.
 *
 * Status codes: 400 invalid times, 403 not the owner / wrong role, 404 unknown slot or tutor,
 * 409 overlaps another slot of the tutor, or slot has a confirmed session.
 */
@RestController
@RequestMapping("/api/slots")
@RequiredArgsConstructor
@Tag(name = "Time slots", description = "Publish and browse tutor availability")
@SecurityRequirement(name = "bearerAuth")
public class TimeSlotController {

    private final TimeSlotService service;

    @PostMapping
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Publish a time slot (tutor)",
            description = "A tutor's published slots must not overlap.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Slot published"),
            @ApiResponse(responseCode = "400", description = "End not after start, or start in the past"),
            @ApiResponse(responseCode = "403", description = "Caller is not a tutor"),
            @ApiResponse(responseCode = "409", description = "Overlaps an existing slot")
    })
    public ResponseEntity<TimeSlotResponse> publish(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @Valid @RequestBody TimeSlotRequest body) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.publish(caller, body));
    }

    @GetMapping("/mine")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "List my own slots (tutor)")
    public Page<TimeSlotResponse> mine(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listMine(caller, pageable);
    }

    @GetMapping
    @PreAuthorize("hasAnyRole('LEARNER','TUTOR')")
    @Operation(summary = "Browse a tutor's slots",
            description = "Use openOnly=true to see only future slots that are not yet booked.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Slots of the tutor"),
            @ApiResponse(responseCode = "404", description = "Tutor not found")
    })
    public Page<TimeSlotResponse> forTutor(
            @RequestParam Long tutorId,
            @RequestParam(defaultValue = "true") boolean openOnly,
            @PageableDefault(size = 20, sort = "startTime", direction = Sort.Direction.ASC) Pageable pageable) {
        return service.listForTutor(tutorId, openOnly, pageable);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('TUTOR')")
    @Operation(summary = "Delete one of my slots (owning tutor)")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Slot deleted"),
            @ApiResponse(responseCode = "403", description = "Caller does not own the slot"),
            @ApiResponse(responseCode = "404", description = "Slot not found"),
            @ApiResponse(responseCode = "409", description = "Slot has a confirmed session")
    })
    public ResponseEntity<Void> delete(
            @AuthenticationPrincipal AuthenticatedUser caller,
            @PathVariable Long id) {
        service.delete(caller, id);
        return ResponseEntity.noContent().build();
    }
}
