package com.pipeline.xmlgen.controller;

import com.pipeline.xmlgen.model.XmlGenerateRequest;
import com.pipeline.xmlgen.model.XmlGenerationResult;
import com.pipeline.xmlgen.service.XmlGenerationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * REST controller for XML generation.
 */
@Slf4j
@RestController
@RequestMapping("/api/v1/xml")
@RequiredArgsConstructor
public class XmlController {

    private final XmlGenerationService xmlGenerationService;

    /**
     * POST /api/v1/xml/generate
     * Generates XML from validated payload, uploads to S3, publishes to Kafka.
     */
    @PostMapping("/generate")
    public ResponseEntity<XmlGenerationResult> generate(@RequestBody XmlGenerateRequest request) {
        log.info("XML generation request: requestId={}", request.getRequestId());
        XmlGenerationResult result = xmlGenerationService.generate(
                request.getRequestId(),
                request.getValidatedPayload(),
                request.getVersion() != null ? request.getVersion() : 1
        );
        log.info("XML generated: s3Key={}, version={}", result.getS3Key(), result.getXmlVersion());
        return ResponseEntity.ok(result);
    }

    /**
     * GET /api/v1/xml/{requestId}
     * Returns pre-signed S3 URL for XML download.
     */
    @GetMapping("/{requestId}")
    public ResponseEntity<Map<String, Object>> getXml(@PathVariable Long requestId) {
        log.info("Fetching XML for requestId={}", requestId);
        String presignedUrl = xmlGenerationService.getPresignedUrl(requestId);
        return ResponseEntity.ok(Map.of(
                "requestId", requestId,
                "downloadUrl", presignedUrl,
                "expiresIn", "1 hour"
        ));
    }
}
