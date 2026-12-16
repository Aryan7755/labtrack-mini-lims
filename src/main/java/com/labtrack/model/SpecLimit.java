package com.labtrack.model;
import lombok.Data;
import java.math.BigDecimal;
@Data public class SpecLimit {
    private Long id, testDefId; private String material, ruleScript;
    private BigDecimal minValue, maxValue;
}
