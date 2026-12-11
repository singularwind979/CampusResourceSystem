package com.zhaoyuyang.crs.enums;

import org.junit.Test;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

public class ReserveStatusTest {

    @Test
    public void pendingCanTransitionToPassRejectAndCancelOnly() {
        assertTrue(ReserveStatus.PENDING.canTransitionTo(ReserveStatus.PASS));
        assertTrue(ReserveStatus.PENDING.canTransitionTo(ReserveStatus.REJECT));
        assertTrue(ReserveStatus.PENDING.canTransitionTo(ReserveStatus.CANCEL));
        assertFalse(ReserveStatus.PENDING.canTransitionTo(ReserveStatus.PENDING));
    }

    @Test
    public void passCanTransitionToCancelOnly() {
        assertTrue(ReserveStatus.PASS.canTransitionTo(ReserveStatus.CANCEL));
        assertFalse(ReserveStatus.PASS.canTransitionTo(ReserveStatus.PASS));
        assertFalse(ReserveStatus.PASS.canTransitionTo(ReserveStatus.PENDING));
        assertFalse(ReserveStatus.PASS.canTransitionTo(ReserveStatus.REJECT));
    }

    @Test
    public void rejectIsTerminal() {
        for (ReserveStatus target : ReserveStatus.values()) {
            assertFalse(ReserveStatus.REJECT.canTransitionTo(target));
        }
    }

    @Test
    public void cancelIsTerminal() {
        for (ReserveStatus target : ReserveStatus.values()) {
            assertFalse(ReserveStatus.CANCEL.canTransitionTo(target));
        }
    }
}