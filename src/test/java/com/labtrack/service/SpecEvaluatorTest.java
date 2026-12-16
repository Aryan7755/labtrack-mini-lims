package com.labtrack.service;

import com.labtrack.model.ResultOutcome;
import com.labtrack.util.AppException;
import org.junit.jupiter.api.Test;
import java.math.BigDecimal;
import static com.labtrack.model.ResultOutcome.*;
import static org.junit.jupiter.api.Assertions.*;

class SpecEvaluatorTest {
    static BigDecimal d(String s) { return new BigDecimal(s); }
    static ResultOutcome ev(String v, String min, String max) {
        return SpecEvaluator.evaluate(d(v), min == null ? null : d(min), max == null ? null : d(max));
    }

    @Test void valuesOnTheLimitPass() {
        assertEquals(PASS, ev("5.5", "5.5", "7"));
        assertEquals(PASS, ev("7.0000", "5.5", "7"));
        assertEquals(PASS, ev("5.50", "5.5000", "7"));
    }
    @Test void justOutsideFails() {
        assertEquals(FAIL, ev("5.4999", "5.5", "7"));
        assertEquals(FAIL, ev("7.0001", "5.5", "7"));
    }
    @Test void oneSidedLimits() {
        assertEquals(PASS, ev("0.5", null, "0.5"));
        assertEquals(FAIL, ev("0.5001", null, "0.5"));
        assertEquals(PASS, ev("80", "80", null));
        assertEquals(FAIL, ev("79.9999", "80", null));
    }
    @Test void formatsText() {
        assertEquals("5.5 - 7", SpecEvaluator.range(d("5.5000"), d("7.0000")));
        assertEquals(">= 80", SpecEvaluator.range(d("80"), null));
        assertEquals("<= 0.5", SpecEvaluator.range(null, d("0.5")));
        assertEquals("100", SpecEvaluator.plain(d("100.0000")));
    }
    @Test void parseRules() {
        assertEquals(0, ResultService.parse("6.1234", "pH").compareTo(d("6.1234")));
        assertEquals(0, ResultService.parse("6.12340", "pH").compareTo(d("6.1234")));
        assertThrows(AppException.Validation.class, () -> ResultService.parse("6.12345", "pH"));
        assertThrows(AppException.Validation.class, () -> ResultService.parse("abc", "pH"));
        assertThrows(AppException.Validation.class, () -> ResultService.parse("100000000", "pH"));
        assertThrows(AppException.Validation.class, () -> ResultService.parse("NaN", "pH"));
    }
}
