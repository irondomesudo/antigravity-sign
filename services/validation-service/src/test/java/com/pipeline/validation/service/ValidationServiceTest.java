package com.pipeline.validation.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.pipeline.validation.exception.DuplicateRequestException;
import com.pipeline.validation.model.ValidationRequest;
import com.pipeline.validation.model.ValidationResult;
import com.pipeline.validation.model.ValidationStatus;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;
import org.springframework.test.util.ReflectionTestUtils;
import org.springframework.web.client.RestTemplate;
import java.time.Duration;
import java.util.Map;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {
    @Mock private RedisTemplate<String, String> redisTemplate;
    @Mock private ValueOperations<String, String> valueOps;
    @Mock private RestTemplate restTemplate;
    @Spy  private ObjectMapper objectMapper = new ObjectMapper();
    @InjectMocks private ValidationService validationService;

    @BeforeEach
    void setUp() {
        ReflectionTestUtils.setField(validationService, "idGenerationServiceUrl", "http://localhost:8082");
        lenient().when(redisTemplate.opsForValue()).thenReturn(valueOps);
    }

    @Test @DisplayName("Validate new request successfully")
    void shouldValidate() {
        var req = new ValidationRequest();
        req.setPayload(Map.of("name", "test")); req.setServiceTag("svc");
        when(valueOps.setIfAbsent(anyString(), eq("PROCESSING"), any(Duration.class))).thenReturn(true);
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class))).thenReturn(Map.of("id", 999L));
        ValidationResult result = validationService.validate(req);
        assertNotNull(result);
        assertEquals(ValidationStatus.VALID, result.getStatus());
        assertEquals(999L, result.getRequestId());
    }

    @Test @DisplayName("Reject duplicate request")
    void shouldRejectDuplicate() {
        var req = new ValidationRequest();
        req.setPayload(Map.of("name", "dup"));
        when(valueOps.setIfAbsent(anyString(), eq("PROCESSING"), any(Duration.class))).thenReturn(false);
        assertThrows(DuplicateRequestException.class, () -> validationService.validate(req));
    }

    @Test @DisplayName("Fallback ID on service failure")
    void shouldFallback() {
        var req = new ValidationRequest();
        req.setPayload(Map.of("name", "fb")); req.setServiceTag("t");
        when(valueOps.setIfAbsent(anyString(), eq("PROCESSING"), any(Duration.class))).thenReturn(true);
        when(restTemplate.postForObject(anyString(), any(), eq(Map.class))).thenThrow(new RuntimeException("down"));
        assertTrue(validationService.validate(req).getRequestId() > 0);
    }

    @Test @DisplayName("Status lookup")
    void statusLookup() {
        when(valueOps.get("status:123")).thenReturn(null);
        assertEquals("UNKNOWN", validationService.getRequestStatus(123L));
        when(valueOps.get("status:456")).thenReturn("PROCESSED");
        assertEquals("PROCESSED", validationService.getRequestStatus(456L));
    }
}
