package com.labtrack.service;

import com.labtrack.model.*;
import org.junit.jupiter.api.Test;
import static com.labtrack.model.SampleStatus.*;
import static org.junit.jupiter.api.Assertions.*;

class SampleStateMachineTest {
    @Test void allowsForwardPath() {
        assertTrue(SampleStateMachine.find(RECEIVED, IN_TESTING).isPresent());
        assertTrue(SampleStateMachine.find(IN_TESTING, REVIEWED).isPresent());
        assertTrue(SampleStateMachine.find(REVIEWED, APPROVED).isPresent());
    }
    @Test void blocksSkippingAndLeavingApproved() {
        assertTrue(SampleStateMachine.find(RECEIVED, APPROVED).isEmpty());
        assertTrue(SampleStateMachine.find(RECEIVED, REVIEWED).isEmpty());
        assertTrue(SampleStateMachine.find(APPROVED, IN_TESTING).isEmpty());
    }
    @Test void rejectNeedsReason() {
        assertTrue(SampleStateMachine.find(REVIEWED, IN_TESTING).orElseThrow().isNeedsReason());
    }
    @Test void approverSeesApproveAndReject() {
        assertEquals(2, SampleStateMachine.availableFor(REVIEWED, Role.APPROVER).size());
    }
    @Test void analystHasNothingOnReviewed() {
        assertTrue(SampleStateMachine.availableFor(REVIEWED, Role.ANALYST).isEmpty());
    }
}
