package com.pipeline.validation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.validation.exception.DuplicateRequestException;
import com.pipeline.validation.model.ValidationRequest;
import com.pipeline.validation.model.ValidationResult;
import com.pipeline.validation.model.ValidationStatus;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Duration;
import java.util.Base64;
import java.util.Map;

/**
 * Core validation business logic:
 * 1. Compute SHA-256 hash of payload
 * 2. Atomic dedup check via Redis SETNX
 * 3. Schema validation via JSR-380 (handled by @Valid in controller)
 * 4. Call ID Generation Service for Snowflake ID
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class ValidationService {

    private final RedisTemplate<String, String> redisTemplate;
    private final ObjectMapper objectMapper;
    private final RestTemplate restTemplate;

    @Value("${id-generation.service.url:http://localhost:8082}")
    private String idGenerationServiceUrl;

    private static final Duration DEDUP_TTL = Duration.ofHours(24);
    private static final String DEDUP_KEY_PREFIX = "dedup:";
    private static final String STATUS_KEY_PREFIX = "status:";

    /**
     * Validates a request with dedup checking and ID generation.
     *
     * @param request The incoming validation request
     * @return ValidationResult with generated ID and status
     * @throws DuplicateRequestException if the payload hash already exists in Redis
     */
    public ValidationResult validate(ValidationRequest request) {
        // Step 1: Compute hash of payload
        String hash = computeHash(request.getPayload());
        String redisKey = DEDUP_KEY_PREFIX + hash;

        log.debug("Computed hash: {} for dedup key: {}", hash, redisKey);

        // Step 2: Atomic dedup check using SETNX
        Boolean isNew = redisTemplate.opsForValue()
                .setIfAbsent(redisKey, "PROCESSING", DEDUP_TTL);

        if (Boolean.FALSE.equals(isNew)) {
            log.warn("Duplicate request detected: hash={}", hash);
            throw new DuplicateRequestException("Duplicate request detected: " + hash);
        }

        log.info("New request accepted: hash={}", hash);

        // Step 3: Call ID Generation Service
        Long generatedId = generateId(request.getServiceTag());
        log.info("Generated Snowflake ID: {}", generatedId);

        // Step 4: Update status in Redis
        redisTemplate.opsForValue().set(
                STATUS_KEY_PREFIX + generatedId, "VALID", Duration.ofDays(7));

        return ValidationResult.builder()
                .requestId(generatedId)
                .hash(hash)
                .status(ValidationStatus.VALID)
                .valid(true)
                .build();
    }

    /**
     * Gets the current processing status of a request from Redis.
     */
    public String getRequestStatus(Long requestId) {
        String status = redisTemplate.opsForValue().get(STATUS_KEY_PREFIX + requestId);
        return status != null ? status : "UNKNOWN";
    }

    /**
     * Calls the ID Generation Service to get a Snowflake ID.
     */
    @SuppressWarnings("unchecked")
    private Long generateId(String serviceTag) {
        try {
            Map<String, Object> body = Map.of("serviceTag", serviceTag != null ? serviceTag : "validation-service");
            Map<String, Object> response = restTemplate.postForObject(
                    idGenerationServiceUrl + "/api/v1/ids/generate",
                    body,
                    Map.class
            );
            if (response != null && response.containsKey("id")) {
                return ((Number) response.get("id")).longValue();
            }
            throw new RuntimeException("Invalid response from ID Generation Service");
        } catch (Exception e) {
            log.error("Failed to generate ID, using fallback", e);
            // Fallback: timestamp-based ID
            return System.currentTimeMillis() * 1000 + (long) (Math.random() * 1000);
        }
    }

    /**
     * Computes SHA-256 hash of the payload object.
     */
    private String computeHash(Object payload) {
        try {
            String json = objectMapper.writeValueAsString(payload);
            MessageDigest digest = MessageDigest.getInstance("SHA-256");
            byte[] hashBytes = digest.digest(json.getBytes(StandardCharsets.UTF_8));
            return Base64.getEncoder().encodeToString(hashBytes);
        } catch (Exception e) {
            throw new RuntimeException("Failed to compute hash", e);
        }
    }
}
