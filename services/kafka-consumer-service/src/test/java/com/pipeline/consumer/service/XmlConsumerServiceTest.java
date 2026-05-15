package com.pipeline.consumer.service;

import com.pipeline.consumer.model.RequestStatus;
import com.pipeline.consumer.model.XmlGeneratedEvent;
import com.pipeline.consumer.model.XmlMetadata;
import com.pipeline.consumer.repository.RequestRepository;
import com.pipeline.consumer.repository.XmlMetadataRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import java.time.Duration;
import java.time.Instant;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class XmlConsumerServiceTest {
    @Mock private RequestRepository requestRepo;
    @Mock private XmlMetadataRepository metadataRepo;
    @Mock private RedisTemplate<String, String> redisTemplate;
    @Mock private ValueOperations<String, String> valueOps;
    @InjectMocks private XmlConsumerService service;
    private XmlGeneratedEvent event;

    @BeforeEach
    void setUp() {
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOps);
        event = XmlGeneratedEvent.builder().requestId(12345L)
                .s3Key("xml/2026-05-14/12345_v1.xml").version(1).generatedAt(Instant.now()).build();
    }

    @Test @DisplayName("Process new event")
    void shouldProcess() {
        when(valueOps.setIfAbsent(eq("consumed:12345"), eq("DONE"), any(Duration.class))).thenReturn(true);
        service.consume(event, 0, 100L);
        var captor = ArgumentCaptor.forClass(XmlMetadata.class);
        verify(metadataRepo).save(captor.capture());
        assertEquals(12345L, captor.getValue().getRequestId());
        verify(requestRepo).updateStatus(12345L, RequestStatus.PROCESSED);
    }

    @Test @DisplayName("Skip duplicate event")
    void shouldSkipDuplicate() {
        when(valueOps.setIfAbsent(eq("consumed:12345"), eq("DONE"), any(Duration.class))).thenReturn(false);
        service.consume(event, 0, 100L);
        verify(metadataRepo, never()).save(any());
    }

    @Test @DisplayName("Cleanup on failure")
    void shouldCleanupOnError() {
        when(valueOps.setIfAbsent(eq("consumed:12345"), eq("DONE"), any(Duration.class))).thenReturn(true);
        doThrow(new RuntimeException("DB error")).when(metadataRepo).save(any());
        assertThrows(RuntimeException.class, () -> service.consume(event, 0, 100L));
        verify(redisTemplate).delete("consumed:12345");
    }
}
