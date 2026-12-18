package com.example.peertutoring.domain;

import java.util.EnumSet;
import java.util.Set;

/**
 * Workflow states for a {@link SessionRequest}.
 *
 * PENDING   -> CONFIRMED | DECLINED | CANCELLED
 * CONFIRMED -> CANCELLED | COMPLETED
 * DECLINED, CANCELLED, COMPLETED are terminal.
 */
public enum RequestStatus {
    PENDING,
    CONFIRMED,
    DECLINED,
    CANCELLED,
    COMPLETED;

    public Set<RequestStatus> allowedNext() {
        return switch (this) {
            case PENDING -> EnumSet.of(CONFIRMED, DECLINED, CANCELLED);
            case CONFIRMED -> EnumSet.of(CANCELLED, COMPLETED);
            case DECLINED, CANCELLED, COMPLETED -> EnumSet.noneOf(RequestStatus.class);
        };
    }

    public boolean canTransitionTo(RequestStatus next) {
        return allowedNext().contains(next);
    }
}
