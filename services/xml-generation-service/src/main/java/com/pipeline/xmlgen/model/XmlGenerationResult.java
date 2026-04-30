package com.pipeline.xmlgen.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * Result returned after XML generation.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XmlGenerationResult {

    private String s3Key;
    private int xmlVersion;
    private Instant generatedAt;
}
