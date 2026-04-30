package com.pipeline.validation.controller;

import com.pipeline.validation.model.ValidationRequest;
import com.pipeline.validation.model.ValidationResult;
import com.pipeline.validation.service.ValidationService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@Slf4j
@RestController
@RequestMapping("/api/v1/validate")
@RequiredArgsConstructor
public class ValidationController {

    private final ValidationService validationService;

    /**
     * POST /api/v1/validate
     * Validates input, checks for duplicates via Redis, and generates a unique ID.
     */
    @PostMapping
    public ResponseEntity<ValidationResult> validate(@Valid @RequestBody ValidationRequest request) {
        log.info("Received validation request: inputHash={}", request.getInputHash());
        ValidationResult result = validationService.validate(request);
        log.info("Validation complete: requestId={}, status={}", result.getRequestId(), result.getStatus());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/validate/{requestId}/status
     * Returns the current processing status of a request.
     */
    @GetMapping("/{requestId}/status")
    public ResponseEntity<Map<String, Object>> getStatus(@PathVariable Long requestId) {
        log.info("Status check for requestId={}", requestId);
        String status = validationService.getRequestStatus(requestId);
        return ResponseEntity.ok(Map.of(
                "requestId", requestId,
                "status", status
        ));
    }
}
