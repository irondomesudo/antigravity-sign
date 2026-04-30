# XML Pipeline — MNC-Grade System Architecture

> A distributed, event-driven microservices system for high-throughput XML generation, validation, and processing.

---

## Architecture Overview

```
  [React Frontend]
        |
        v
  [API Gateway (Kong)]
        |
        v
  [Validation Service] <-----> [Redis Cache]
        |
        v
  [ID Generation Service (Snowflake)]
        |
        v
  [XML Generation Service] -----> [S3 (XML files)]
        |
        v
  [Kafka Topic: xml-generated]
        |
        v
  [Kafka Consumer Service] -----> [MySQL DB]
```

## Key Metrics

| Metric | Target |
|--------|--------|
| Peak Throughput | 1,000 req/sec |
| Uptime SLA | 99.9% |
| p99 Latency | < 200ms |
| Annual Data | ~50M rows/year |
| XML Output | ~500 files/sec |

## Tech Stack

| Layer | Technology |
|-------|-----------|
| Frontend | React 18 (Vite) |
| API Gateway | Kong / Spring Cloud Gateway |
| Services | Spring Boot 3.2 (Java 17) |
| Messaging | Apache Kafka (10 partitions × 3 replicas) |
| Cache | Redis 7 (SETNX dedup) |
| Database | MySQL 8 (ACID, partitioned) |
| Storage | Amazon S3 (prefix-partitioned) |
| Container | Docker + Kubernetes |
| CI/CD | Jenkins (9-stage pipeline) |
| Testing | JUnit 5 + Testcontainers + k6 |

## Project Structure

```
sign/
├── index.html                     # 📊 Interactive Architecture Dashboard
├── index.css                      # Dashboard styles
├── app.js                         # Dashboard interactivity
├── frontend/                      # ⚛️  React Frontend (Vite)
├── services/                      # ☕ Spring Boot Microservices
│   ├── validation-service/
│   ├── id-generation-service/
│   ├── xml-generation-service/
│   └── kafka-consumer-service/
├── infra/                         # 🏗️  Infrastructure
│   ├── docker/                    # Docker Compose + Dockerfiles
│   ├── k8s/                       # Kubernetes manifests
│   └── sql/                       # MySQL schema
├── ci/                            # 🔄 CI/CD (Jenkinsfile)
├── tests/                         # 🧪 Integration + Load tests
└── docs/                          # 📝 Documentation
```

## Quick Start

### Prerequisites
- Java 17+
- Maven 3.9+
- Docker & Docker Compose
- Node.js 18+ (for React frontend)

### 1. Start Infrastructure (Docker Compose)

```bash
cd infra/docker
docker-compose up -d mysql redis zookeeper kafka
```

### 2. Run Services

```bash
# Terminal 1: Validation Service
cd services/validation-service
mvn spring-boot:run

# Terminal 2: ID Generation Service
cd services/id-generation-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8082"

# Terminal 3: XML Generation Service
cd services/xml-generation-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8083"

# Terminal 4: Kafka Consumer
cd services/kafka-consumer-service
mvn spring-boot:run -Dspring-boot.run.arguments="--server.port=8084"
```

### 3. Run React Frontend

```bash
cd frontend
npm install
npm run dev
```

### 4. Open Architecture Dashboard

```bash
# Open index.html in your browser
open index.html
```

### 5. Test the API

```bash
# Submit a validation request
curl -X POST http://localhost:8081/api/v1/validate \
  -H "Content-Type: application/json" \
  -d '{"payload": {"name": "Test", "amount": 100.00}, "serviceTag": "manual"}'

# Check status
curl http://localhost:8081/api/v1/validate/{requestId}/status
```

## Services

### Validation Service (Port 8081)
- Validates input via JSR-380 annotations
- Redis SETNX for atomic dedup checking
- SHA-256 payload hashing
- Orchestrates ID generation call

### ID Generation Service (Port 8082)
- Snowflake algorithm (64-bit unique IDs)
- Stateless, horizontally scalable
- Clock drift protection

### XML Generation Service (Port 8083)
- JAXB XML marshalling
- S3 upload with versioned keys
- Kafka event publishing (idempotent producer)

### Kafka Consumer Service (Port 8084)
- `@KafkaListener` with 5 concurrent threads
- Idempotent processing via Redis
- Transactional MySQL persistence

## Documentation

- [API Contracts](docs/API_CONTRACTS.md)
- [Deployment Guide](docs/DEPLOYMENT_GUIDE.md)
- [Testing Guide](docs/TESTING_GUIDE.md)
- [Agile Workflow](docs/AGILE_WORKFLOW.md)

## License

Internal use only — MNC proprietary.
