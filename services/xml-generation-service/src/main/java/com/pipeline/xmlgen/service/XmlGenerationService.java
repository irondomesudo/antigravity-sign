package com.pipeline.xmlgen.service;

import com.pipeline.xmlgen.model.XmlGeneratedEvent;
import com.pipeline.xmlgen.model.XmlGenerationResult;
import jakarta.xml.bind.JAXBContext;
import jakarta.xml.bind.JAXBException;
import jakarta.xml.bind.Marshaller;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.stereotype.Service;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.GetObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.GetObjectPresignRequest;

import java.io.StringWriter;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDate;
import java.util.Map;

/**
 * Core XML generation business logic:
 * 1. Marshal payload to XML via JAXB
 * 2. Upload to S3 with versioned key
 * 3. Publish XmlGeneratedEvent to Kafka topic
 */
@Slf4j
@Service
public class XmlGenerationService {

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final KafkaTemplate<String, XmlGeneratedEvent> kafkaTemplate;

    @Value("${aws.s3.bucket:xml-storage-bucket}")
    private String s3Bucket;

    @Value("${kafka.topic.xml-generated:xml-generated}")
    private String kafkaTopic;

    public XmlGenerationService(
            S3Client s3Client,
            S3Presigner s3Presigner,
            KafkaTemplate<String, XmlGeneratedEvent> kafkaTemplate) {
        this.s3Client = s3Client;
        this.s3Presigner = s3Presigner;
        this.kafkaTemplate = kafkaTemplate;
    }

    /**
     * Generates XML, uploads to S3, and publishes Kafka event.
     *
     * @param requestId        Snowflake ID for this request
     * @param validatedPayload The validated data to convert to XML
     * @param version          XML schema version
     * @return Result containing S3 key and version
     */
    public XmlGenerationResult generate(Long requestId, Object validatedPayload, int version) {
        // Step 1: Convert payload to XML string
        String xmlContent = marshalToXml(validatedPayload);
        log.debug("Marshalled XML content ({} chars) for requestId={}", xmlContent.length(), requestId);

        // Step 2: Build S3 key with date-based prefix for partitioning
        String s3Key = String.format("xml/%s/%d_v%d.xml",
                LocalDate.now(), requestId, version);

        // Step 3: Upload to S3
        s3Client.putObject(
                PutObjectRequest.builder()
                        .bucket(s3Bucket)
                        .key(s3Key)
                        .contentType("application/xml")
                        .metadata(Map.of(
                                "requestId", String.valueOf(requestId),
                                "version", String.valueOf(version),
                                "generatedAt", Instant.now().toString()
                        ))
                        .build(),
                RequestBody.fromString(xmlContent)
        );
        log.info("Uploaded XML to S3: bucket={}, key={}", s3Bucket, s3Key);

        // Step 4: Publish event to Kafka
        XmlGeneratedEvent event = XmlGeneratedEvent.builder()
                .requestId(requestId)
                .s3Key(s3Key)
                .version(version)
                .generatedAt(Instant.now())
                .build();

        kafkaTemplate.send(kafkaTopic, String.valueOf(requestId), event)
                .whenComplete((result, ex) -> {
                    if (ex != null) {
                        log.error("Failed to publish Kafka event for requestId={}", requestId, ex);
                    } else {
                        log.info("Published to Kafka: topic={}, partition={}, offset={}",
                                result.getRecordMetadata().topic(),
                                result.getRecordMetadata().partition(),
                                result.getRecordMetadata().offset());
                    }
                });

        return XmlGenerationResult.builder()
                .s3Key(s3Key)
                .xmlVersion(version)
                .generatedAt(Instant.now())
                .build();
    }

    /**
     * Generates a pre-signed S3 URL for downloading XML.
     */
    public String getPresignedUrl(Long requestId) {
        // In production, look up the actual S3 key from metadata DB
        String s3Key = String.format("xml/%s/%d_v1.xml", LocalDate.now(), requestId);

        GetObjectPresignRequest presignRequest = GetObjectPresignRequest.builder()
                .signatureDuration(Duration.ofHours(1))
                .getObjectRequest(GetObjectRequest.builder()
                        .bucket(s3Bucket)
                        .key(s3Key)
                        .build())
                .build();

        return s3Presigner.presignGetObject(presignRequest).url().toString();
    }

    /**
     * Marshals a payload object to XML string using JAXB.
     * Falls back to simple XML generation if JAXB context fails.
     */
    private String marshalToXml(Object payload) {
        try {
            // Try JAXB marshalling first
            JAXBContext context = JAXBContext.newInstance(payload.getClass());
            Marshaller marshaller = context.createMarshaller();
            marshaller.setProperty(Marshaller.JAXB_FORMATTED_OUTPUT, true);
            marshaller.setProperty(Marshaller.JAXB_ENCODING, "UTF-8");

            StringWriter writer = new StringWriter();
            marshaller.marshal(payload, writer);
            return writer.toString();
        } catch (JAXBException e) {
            log.warn("JAXB marshalling failed, falling back to manual XML generation", e);
            // Fallback: Generate simple XML from the payload
            return generateSimpleXml(payload);
        }
    }

    /**
     * Simple fallback XML generation for non-JAXB annotated objects.
     */
    private String generateSimpleXml(Object payload) {
        StringBuilder xml = new StringBuilder();
        xml.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        xml.append("<request>\n");
        xml.append("  <payload>").append(payload.toString()).append("</payload>\n");
        xml.append("  <generatedAt>").append(Instant.now()).append("</generatedAt>\n");
        xml.append("</request>");
        return xml.toString();
    }
}
