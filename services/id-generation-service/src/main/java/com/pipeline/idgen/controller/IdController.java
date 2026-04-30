package com.pipeline.idgen.controller;

import com.pipeline.idgen.model.IdRequest;
import com.pipeline.idgen.model.IdResponse;
import com.pipeline.idgen.service.SnowflakeIdGenerator;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Instant;

/**
 * REST controller for ID generation.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/ids")
@RequiredArgsConstructor
public class IdController {

    private final SnowflakeIdGenerator idGenerator;

    /**
     * POST /api/v1/ids/generate
     * Generates a unique Snowflake ID.
     */
    @PostMapping("/generate")
    public ResponseEntity<IdResponse> generateId(@RequestBody(required = false) IdRequest request) {
        long id = idGenerator.nextId();
        String serviceTag = (request != null && request.getServiceTag() != null)
                ? request.getServiceTag() : "unknown";

        log.info("Generated ID: {} for service: {}", id, serviceTag);

        return ResponseEntity.ok(IdResponse.builder()
                .id(id)
                .generatedAt(Instant.now())
                .datacenterId(idGenerator.getDatacenterId())
                .machineId(idGenerator.getMachineId())
                .build());
    }

    /**
     * GET /api/v1/ids/health
     * Simple health check.
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("ID Generation Service is running");
    }
}
