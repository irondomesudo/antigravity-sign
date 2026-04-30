package com.pipeline.validation;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.boot.test.web.server.LocalServerPort;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.containers.GenericContainer;
import org.testcontainers.containers.MySQLContainer;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;

import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Integration test using Testcontainers — spins up REAL Redis + MySQL.
 * No mocks — full end-to-end validation flow.
 */
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Testcontainers
@DisplayName("Validation Service Integration Tests")
class ValidationServiceIntegrationTest {

    @Container
    static GenericContainer<?> redis = new GenericContainer<>("redis:7-alpine")
            .withExposedPorts(6379);

    @Container
    static MySQLContainer<?> mysql = new MySQLContainer<>("mysql:8.0")
            .withDatabaseName("xml_pipeline")
            .withUsername("test")
            .withPassword("test");

    @DynamicPropertySource
    static void configureProperties(DynamicPropertyRegistry registry) {
        registry.add("spring.data.redis.host", redis::getHost);
        registry.add("spring.data.redis.port", () -> redis.getMappedPort(6379));
        registry.add("spring.datasource.url", mysql::getJdbcUrl);
        registry.add("spring.datasource.username", mysql::getUsername);
        registry.add("spring.datasource.password", mysql::getPassword);
    }

    @LocalServerPort
    private int port;

    @Autowired
    private TestRestTemplate restTemplate;

    private String baseUrl;

    @BeforeEach
    void setUp() {
        baseUrl = "http://localhost:" + port + "/api/v1/validate";
    }

    @Test
    @DisplayName("Should validate a new request successfully")
    void shouldValidateNewRequest() {
        Map<String, Object> request = Map.of(
                "payload", Map.of(
                        "name", "John Doe",
                        "transactionType", "PAYMENT",
                        "amount", 1500.00
                ),
                "serviceTag", "test-service"
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl, request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).containsKey("requestId");
        assertThat(response.getBody().get("valid")).isEqualTo(true);
        assertThat(response.getBody().get("status")).isEqualTo("VALID");
    }

    @Test
    @DisplayName("Should return 409 for duplicate request")
    void shouldRejectDuplicateRequest() {
        Map<String, Object> request = Map.of(
                "payload", Map.of(
                        "name", "Duplicate Test",
                        "amount", 999.99
                )
        );

        // First request should succeed
        ResponseEntity<Map> first = restTemplate.postForEntity(baseUrl, request, Map.class);
        assertThat(first.getStatusCode()).isEqualTo(HttpStatus.OK);

        // Second identical request should be rejected as duplicate
        ResponseEntity<Map> second = restTemplate.postForEntity(baseUrl, request, Map.class);
        assertThat(second.getStatusCode()).isEqualTo(HttpStatus.CONFLICT);
    }

    @Test
    @DisplayName("Should return 422 for invalid request (null payload)")
    void shouldRejectInvalidRequest() {
        Map<String, Object> request = Map.of(
                "serviceTag", "test-service"
                // Missing required 'payload' field
        );

        ResponseEntity<Map> response = restTemplate.postForEntity(baseUrl, request, Map.class);

        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.UNPROCESSABLE_ENTITY);
    }

    @Test
    @DisplayName("Should return status for existing request")
    void shouldReturnRequestStatus() {
        // First, create a request
        Map<String, Object> request = Map.of(
                "payload", Map.of("name", "Status Check Test", "id", System.currentTimeMillis())
        );

        ResponseEntity<Map> createResponse = restTemplate.postForEntity(baseUrl, request, Map.class);
        assertThat(createResponse.getStatusCode()).isEqualTo(HttpStatus.OK);

        Long requestId = ((Number) createResponse.getBody().get("requestId")).longValue();

        // Check status
        ResponseEntity<Map> statusResponse = restTemplate.getForEntity(
                baseUrl + "/" + requestId + "/status", Map.class);

        assertThat(statusResponse.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(statusResponse.getBody()).containsKey("status");
    }
}
