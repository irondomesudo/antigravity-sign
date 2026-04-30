package com.pipeline.consumer.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Kafka event consumed from 'xml-generated' topic.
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
