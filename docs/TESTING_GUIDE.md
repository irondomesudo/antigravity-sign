# Testing Guide

> Unit tests, integration tests, and load tests for the XML Pipeline.

---

## Testing Strategy Overview

| Level | Framework | What's Tested | Speed |
|-------|-----------|--------------|-------|
| Unit | JUnit 5 + Mockito | Business logic in isolation | ~5s |
| Integration | Testcontainers | Services with real DB/cache | ~30s |
| Load | k6 | Performance under stress | ~3min |

---

## Unit Tests

### Run All Unit Tests

```bash
# All services
cd services/validation-service && mvn test
cd services/id-generation-service && mvn test
cd services/xml-generation-service && mvn test
cd services/kafka-consumer-service && mvn test
```

### Key Unit Tests

#### Validation Service

```java
@ExtendWith(MockitoExtension.class)
class ValidationServiceTest {

    @Mock RedisTemplate<String, String> redisTemplate;
    @Mock IdGenerationClient idClient;
    @InjectMocks ValidationService validationService;

    @Test
    void shouldThrowDuplicateException_whenHashAlreadyExists() {
        ValueOperations<String, String> ops = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(ops);
        when(ops.setIfAbsent(anyString(), anyString(), any())).thenReturn(false);

        assertThrows(DuplicateRequestException.class,
            () -> validationService.validate(mockRequest()));
    }

    @Test
    void shouldReturnValidResult_whenNewRequest() {
        ValueOperations<String, String> ops = mock(ValueOperations.class);
        when(redisTemplate.opsForValue()).thenReturn(ops);
        when(ops.setIfAbsent(anyString(), anyString(), any())).thenReturn(true);
        when(idClient.generateId(anyString())).thenReturn(12345L);

        ValidationResult result = validationService.validate(mockRequest());

        assertThat(result.isValid()).isTrue();
        assertThat(result.getRequestId()).isEqualTo(12345L);
    }
}
```

#### Snowflake ID Generator

```java
class SnowflakeIdGeneratorTest {

    @Test
    void shouldGenerateUniqueIds() {
        SnowflakeIdGenerator gen = new SnowflakeIdGenerator(1, 1);
        Set<Long> ids = new HashSet<>();

        for (int i = 0; i < 10000; i++) {
            ids.add(gen.nextId());
        }

        assertThat(ids).hasSize(10000); // All unique
    }

    @Test
    void shouldGenerateOrderedIds() {
        SnowflakeIdGenerator gen = new SnowflakeIdGenerator(1, 1);
        long prev = 0;

        for (int i = 0; i < 100; i++) {
            long id = gen.nextId();
            assertThat(id).isGreaterThan(prev);
            prev = id;
        }
    }
}
```

---

## Integration Tests (Testcontainers)

### Prerequisites

- Docker running locally
- Testcontainers dependency in pom.xml

### Run Integration Tests

```bash
cd services/validation-service
mvn verify -P integration
```

### What It Does

The integration test (`ValidationServiceIntegrationTest.java`) spins up **real containers**:

- **Redis 7** — for dedup checking
- **MySQL 8** — for data persistence

It tests:
1. ✅ New request validation succeeds
2. ✅ Duplicate request returns 409
3. ✅ Invalid request returns 422
4. ✅ Status endpoint returns correct status

### Test File Location

```
tests/integration/ValidationServiceIntegrationTest.java
```

---

## Load Tests (k6)

### Prerequisites

```bash
# Install k6
# macOS
brew install k6

# Linux
sudo gpg -k
sudo gpg --no-default-keyring --keyring /usr/share/keyrings/k6-archive-keyring.gpg \
  --keyserver hkp://keyserver.ubuntu.com:80 --recv-keys C5AD17C747E3415A3642D57D77C6C491D6AC1D68
echo "deb [signed-by=/usr/share/keyrings/k6-archive-keyring.gpg] https://dl.k6.io/deb stable main" \
  | sudo tee /etc/apt/sources.list.d/k6.list
sudo apt-get update && sudo apt-get install k6
```

### Run Load Test

```bash
# Against local services
k6 run tests/load/k6-load-test.js

# Against custom URL
k6 run tests/load/k6-load-test.js --env API_URL=http://api-gateway:8000

# With JSON output
k6 run tests/load/k6-load-test.js --out json=results.json
```

### Load Test Stages

| Stage | Duration | Virtual Users | Purpose |
|-------|----------|---------------|---------|
| Ramp up | 30s | 0 → 50 | Warm up |
| Ramp up | 30s | 50 → 200 | Increase load |
| Sustain | 1m | 500 | Peak load |
| Ramp down | 30s | 200 | Cool down |
| Cool down | 30s | 0 | Drain |

### Thresholds

| Metric | Threshold | Description |
|--------|-----------|-------------|
| `http_req_duration` p95 | < 200ms | 95th percentile response time |
| `http_req_duration` p99 | < 500ms | 99th percentile response time |
| `http_req_failed` | < 1% | Error rate |
| `validation_duration` p95 | < 150ms | Custom validation metric |
| `validation_errors` | < 100 | Total validation errors |

### Sample Output

```
✓ validate: status is 200
✓ validate: has requestId
✓ validate: response time < 200ms
✓ status: status is 200

     http_req_duration.........: avg=45ms  min=8ms  med=32ms  max=312ms  p(90)=95ms  p(95)=142ms
     http_req_failed...........: 0.23%  ✓ 12      ✗ 5148
     validation_duration.......: avg=42ms  p(95)=138ms
```

---

## Coverage Reports

### Generate JaCoCo Report

```bash
cd services/validation-service
mvn test jacoco:report
open target/site/jacoco/index.html
```

### Minimum Coverage Targets

| Package | Target |
|---------|--------|
| Service layer | 80% |
| Controller layer | 70% |
| Model layer | 50% (getters/setters) |
| Config layer | 30% |
