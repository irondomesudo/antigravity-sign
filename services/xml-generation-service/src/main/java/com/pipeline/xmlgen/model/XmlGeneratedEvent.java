package com.pipeline.xmlgen.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Kafka event published when XML is generated and uploaded to S3.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XmlGeneratedEvent {

    private Long requestId;
    private String s3Key;
    private int version;
    private Instant generatedAt;
}
