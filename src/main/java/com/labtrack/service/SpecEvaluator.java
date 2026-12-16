package com.labtrack.service;

import com.labtrack.model.ResultOutcome;
import java.math.BigDecimal;

public final class SpecEvaluator {
    /** Limits are inclusive. A null limit means unbounded on that side. */
    public static ResultOutcome evaluate(BigDecimal value, BigDecimal min, BigDecimal max) {
        if (min != null && value.compareTo(min) < 0) return ResultOutcome.FAIL;
        if (max != null && value.compareTo(max) > 0) return ResultOutcome.FAIL;
        return ResultOutcome.PASS;
    }
    public static String plain(BigDecimal b) { return b == null ? "" : b.stripTrailingZeros().toPlainString(); }
    public static String range(BigDecimal min, BigDecimal max) {
        if (min != null && max != null) return plain(min) + " - " + plain(max);
        if (min != null) return ">= " + plain(min);
        if (max != null) return "<= " + plain(max);
        return "-";
    }
    private SpecEvaluator() {}
}
