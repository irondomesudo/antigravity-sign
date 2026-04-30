package com.pipeline.xmlgen.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Incoming request to generate XML.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class XmlGenerateRequest {

    private Long requestId;
    private Object validatedPayload;
    private Integer version;
}
