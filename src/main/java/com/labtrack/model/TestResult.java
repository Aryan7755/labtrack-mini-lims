package com.labtrack.model;
import lombok.Data;
import java.math.BigDecimal;
import java.time.LocalDateTime;
@Data public class TestResult {
    private Long id, sampleId, testDefId, enteredBy; private BigDecimal resultValue;
    private ResultOutcome outcome; private LocalDateTime enteredAt; private String testName, unit;
}
