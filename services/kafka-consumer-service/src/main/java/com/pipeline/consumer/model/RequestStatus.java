package com.pipeline.consumer.model;

/**
 * Possible request statuses.
 */
public enum RequestStatus {
    PENDING,
    VALIDATING,
    PROCESSING,
    PROCESSED,
    FAILED
}
