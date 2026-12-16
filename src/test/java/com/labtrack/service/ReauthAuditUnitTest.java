package com.labtrack.service;

import com.labtrack.model.SampleStatus;
import com.labtrack.util.AppException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import java.time.*;
import static org.junit.jupiter.api.Assertions.*;

class ReauthAuditUnitTest {
    final Instant now = Instant.parse("2026-01-01T10:00:00Z");

    @Test void validWithinWindow() {
        assertTrue(Reauth.isValid(now.minusSeconds(30), now));
        assertTrue(Reauth.isValid(now.minusSeconds(119), now));
        assertTrue(Reauth.isValid(now.minusSeconds(120), now));
    }
    @Test void expiredAfterTwoMinutes() {
        assertFalse(Reauth.isValid(now.minusSeconds(121), now));
    }
    @Test void missingOrFutureIsInvalid() {
        assertFalse(Reauth.isValid(null, now));
        assertFalse(Reauth.isValid(now.plusSeconds(60), now));
    }
    @Test void formatsValues() {
        assertNull(AuditService.text(null));
        assertEquals("6", AuditService.text(new BigDecimal("6.0000")));
        assertEquals("0", AuditService.text(new BigDecimal("0.000")));
        assertEquals("2026-01-02 03:04", AuditService.text(LocalDateTime.of(2026, 1, 2, 3, 4)));
        assertEquals("RECEIVED", AuditService.text(SampleStatus.RECEIVED));
    }
    @Test void reasonRules() {
        assertNull(AuditService.reason("   ", false));
        assertEquals("x", AuditService.reason(" x ", true));
        assertThrows(AppException.Validation.class, () -> AuditService.reason(null, true));
        assertThrows(AppException.Validation.class, () -> AuditService.reason("a".repeat(256), false));
    }
}
