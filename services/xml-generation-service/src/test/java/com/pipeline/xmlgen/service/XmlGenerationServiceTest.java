package com.pipeline.xmlgen.service;

import com.pipeline.xmlgen.model.XmlGeneratedEvent;
import com.pipeline.xmlgen.model.XmlGenerationResult;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.kafka.core.KafkaTemplate;
import org.springframework.test.util.ReflectionTestUtils;
import software.amazon.awssdk.core.sync.RequestBody;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.PutObjectRequest;
import software.amazon.awssdk.services.s3.model.PutObjectResponse;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import java.util.concurrent.CompletableFuture;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XmlGenerationServiceTest {
    @Mock private S3Client s3Client;
    @Mock private S3Presigner s3Presigner;
    @Mock private KafkaTemplate<String, XmlGeneratedEvent> kafkaTemplate;
    private XmlGenerationService service;

    @BeforeEach
    void setUp() {
        service = new XmlGenerationService(s3Client, s3Presigner, kafkaTemplate);
        ReflectionTestUtils.setField(service, "s3Bucket", "test-bucket");
        ReflectionTestUtils.setField(service, "kafkaTopic", "xml-generated");
    }

    @Test @DisplayName("Generate, upload to S3, publish to Kafka")
    void shouldGenerate() {
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());
        when(kafkaTemplate.send(anyString(), anyString(), any(XmlGeneratedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        XmlGenerationResult result = service.generate(12345L, "payload", 1);
        assertNotNull(result);
        assertTrue(result.getS3Key().contains("12345"));
        assertTrue(result.getS3Key().endsWith("_v1.xml"));
        verify(s3Client).putObject(any(PutObjectRequest.class), any(RequestBody.class));
        verify(kafkaTemplate).send(eq("xml-generated"), eq("12345"), any(XmlGeneratedEvent.class));
    }

    @Test @DisplayName("S3 metadata is correct")
    void shouldSetMetadata() {
        when(s3Client.putObject(any(PutObjectRequest.class), any(RequestBody.class)))
                .thenReturn(PutObjectResponse.builder().build());
        when(kafkaTemplate.send(anyString(), anyString(), any(XmlGeneratedEvent.class)))
                .thenReturn(CompletableFuture.completedFuture(null));
        service.generate(555L, "data", 2);
        var captor = ArgumentCaptor.forClass(PutObjectRequest.class);
        verify(s3Client).putObject(captor.capture(), any(RequestBody.class));
        assertEquals("test-bucket", captor.getValue().bucket());
        assertEquals("555", captor.getValue().metadata().get("requestId"));
    }
}
