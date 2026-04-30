package com.pipeline.validation.model;

import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * Incoming validation request payload.
 * Validated via JSR-380 annotations.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ValidationRequest {

    private String inputHash;

    @NotNull(message = "Payload must not be null")
    private Object payload;

    private String serviceTag;
}
