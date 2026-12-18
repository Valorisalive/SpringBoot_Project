package com.example.peertutoring;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.api.Test;

/**
 * Placeholder for the demo's failure case. Plan:
 *  - seed one tutor, one slot, two learners with PENDING requests for that slot
 *  - fire two POST /api/session-requests/{id}/accept calls at once (ExecutorService + CountDownLatch)
 *  - assert exactly one 200 and one 409, and exactly one CONFIRMED row for the slot
 *  - assert a different tutor gets 403 on both requests
 */
class SessionRequestConcurrencyIT {

    @Test
    @Disabled("TODO: implement once the service is complete")
    void onlyOneOfTwoConcurrentAcceptsSucceeds() {
    }
}
