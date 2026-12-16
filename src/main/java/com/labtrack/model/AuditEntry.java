package com.labtrack.model;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class AuditEntry {
    private Long id, entityId, changedBy; private String entityType, fieldName, oldValue, newValue, reason, changedByName, sampleCode;
    private LocalDateTime changedAt;
}
