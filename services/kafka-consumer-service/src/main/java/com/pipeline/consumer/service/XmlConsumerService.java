package com.pipeline.consumer.service;

import com.pipeline.consumer.model.Request;
import com.pipeline.consumer.model.RequestStatus;
import com.pipeline.consumer.model.XmlGeneratedEvent;
import com.pipeline.consumer.model.XmlMetadata;
import com.pipeline.consumer.repository.RequestRepository;
import com.pipeline.consumer.repository.XmlMetadataRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.kafka.support.KafkaHeaders;
import org.springframework.messaging.handler.annotation.Header;
import org.springframework.messaging.handler.annotation.Payload;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;

/**
 * Kafka Consumer — listens to 'xml-generated' topic.
 *
 * Features:
 * - Idempotent processing via Redis SETNX
 * - Transactional persistence to MySQL
 * - Status update in Redis for query service
 * - Structured logging with partition/offset metadata
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class XmlConsumerService {

    private final RequestRepository requestRepository;
    private final XmlMetadataRepository xmlMetadataRepository;
    private final RedisTemplate<String, String> redisTemplate;

    private static final String IDEMPOTENCY_PREFIX = "consumed:";
    private static final String STATUS_PREFIX = "status:";
    private static final Duration IDEMPOTENCY_TTL = Duration.ofDays(7);

    /**
     * Consumes XmlGeneratedEvent from Kafka.
     * Uses 5 concurrent consumer threads for parallel processing.
     */
    @KafkaListener(
            topics = "${kafka.topic.xml-generated:xml-generated}",
            groupId = "${kafka.consumer.group-id:xml-consumer-group}",
            concurrency = "${kafka.consumer.concurrency:5}"
    )
    @Transactional
    public void consume(
            @Payload XmlGeneratedEvent event,
            @Header(KafkaHeaders.RECEIVED_PARTITION) int partition,
            @Header(KafkaHeaders.OFFSET) long offset) {

        log.info("Consuming event: requestId={}, partition={}, offset={}",
                event.getRequestId(), partition, offset);

        // Step 1: Idempotency check — avoid re-processing on Kafka retry/rebalance
        String idempotencyKey = IDEMPOTENCY_PREFIX + event.getRequestId();
        Boolean isNew = redisTemplate.opsForValue()
                .setIfAbsent(idempotencyKey, "DONE", IDEMPOTENCY_TTL);

        if (Boolean.FALSE.equals(isNew)) {
            log.warn("Duplicate Kafka event skipped: requestId={}, partition={}, offset={}",
                    event.getRequestId(), partition, offset);
            return;
        }

        try {
            // Step 2: Persist XML metadata to MySQL
            XmlMetadata metadata = XmlMetadata.builder()
                    .requestId(event.getRequestId())
                    .s3Key(event.getS3Key())
                    .version(event.getVersion())
                    .generatedAt(event.getGeneratedAt())
                    .build();

            xmlMetadataRepository.save(metadata);
            log.info("Persisted XML metadata: requestId={}, s3Key={}",
                    event.getRequestId(), event.getS3Key());

            // Step 3: Update request status to PROCESSED
            requestRepository.updateStatus(event.getRequestId(), RequestStatus.PROCESSED);

            // Step 4: Update status in Redis for fast lookups
            redisTemplate.opsForValue().set(
                    STATUS_PREFIX + event.getRequestId(),
                    "PROCESSED",
                    Duration.ofDays(30)
            );

            log.info("Successfully processed event: requestId={}", event.getRequestId());

        } catch (Exception e) {
            // Remove idempotency key so retry can re-process
            redisTemplate.delete(idempotencyKey);
            log.error("Failed to process event: requestId={}", event.getRequestId(), e);
            throw e; // Rethrow for Kafka retry mechanism
        }
    }
}
