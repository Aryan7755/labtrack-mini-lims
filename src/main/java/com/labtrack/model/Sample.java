package com.labtrack.model;
import lombok.Data;
import java.time.LocalDateTime;
@Data public class Sample {
    private Long id; private String sampleCode, material, batchNo;
    private LocalDateTime receivedAt, createdAt; private SampleStatus status; private Long createdBy;
}
