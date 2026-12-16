package com.labtrack.model;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class StatusChange {
    private Long id, sampleId; private String fromStatus, toStatus, changedByName, reason;
    private LocalDateTime changedAt;
}
