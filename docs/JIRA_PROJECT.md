# XML Processing Platform — Jira Project Plan

> **Project Key:** XML | **Project Name:** XML Processing Platform
> **Methodology:** Scrum | **Sprint Duration:** 2 weeks | **Total Sprints:** 5

---

## Issue Hierarchy

```
Epic ──→ Stories (user-facing outcomes)
    └──→ Tasks (engineering/internal work)
         └──→ Sub-tasks (implementation units)
```

## Workflow States

```
┌──────────┐    ┌─────────────┐    ┌─────────────┐    ┌──────┐    ┌──────┐
│  To Do   │ →  │ In Progress │ →  │ Code Review │ →  │  QA  │ →  │ Done │
└──────────┘    └─────────────┘    └─────────────┘    └──────┘    └──────┘
```

---

## Epics

| Key | Epic | Labels | Sprint(s) |
|-----|------|--------|-----------|
| XML-EPIC-1 | Frontend Setup (React) | `react`, `frontend` | Sprint 1, 2 |
| XML-EPIC-2 | API Gateway & Validation Service | `spring-boot`, `redis` | Sprint 1 |
| XML-EPIC-3 | ID Generation Service | `spring-boot` | Sprint 2 |
| XML-EPIC-4 | XML Generation Service | `spring-boot`, `s3` | Sprint 2 |
| XML-EPIC-5 | Kafka Integration | `kafka` | Sprint 2, 3 |
| XML-EPIC-6 | Consumer & Persistence | `kafka`, `mysql` | Sprint 3 |
| XML-EPIC-7 | Redis Integration | `redis` | Sprint 1 |
| XML-EPIC-8 | MySQL & Schema Design | `mysql` | Sprint 1 |
| XML-EPIC-9 | S3 Integration | `s3` | Sprint 2 |
| XML-EPIC-10 | Kubernetes Deployment | `kubernetes` | Sprint 4 |
| XML-EPIC-11 | Jenkins CI/CD | `jenkins` | Sprint 4 |
| XML-EPIC-12 | Testing, Observability & Hardening | `testing` | Sprint 5 |

---

## Bootstrap Tickets (Status: ✅ Done)

| Key | Summary | Type | Status |
|-----|---------|------|--------|
| XML-001 | Create Jira project and configure board | Task | ✅ Done |
| XML-002 | Create Git repo and branching strategy (GitFlow) | Task | ✅ Done |
| XML-003 | Define system architecture and HLD | Task | ✅ Done |
| XML-004 | Create initial backlog and sprint plan | Task | ✅ Done |

---

## Sprint 1 — Foundation (Week 1–2)

> **Goal:** Project setup, React shell, Validation Service, Redis dedup, MySQL schema

### XML-101 — Create React app shell, routing, form page, API client
- **Type:** Story | **Epic:** XML-EPIC-1 | **Points:** 5 | **Priority:** High
- **Labels:** `react`, `frontend`
- **Acceptance Criteria:**
  - [ ] Vite + React 18 app scaffolded
  - [ ] Tab-based navigation (Submit / Status / History)
  - [ ] Axios API client with interceptors configured
  - [ ] Dark theme with glassmorphism UI
  - [ ] Dev server runs on port 3000 with API proxy
- **Sub-tasks:**
  - XML-101-1: Initialize Vite project with React plugin
  - XML-101-2: Create App.jsx with tab navigation
  - XML-101-3: Build SubmitForm component with structured + JSON input modes
  - XML-101-4: Create API client (src/api/client.js) with interceptors
  - XML-101-5: Implement App.css dark theme design system

### XML-102 — Build input validation UI and error states
- **Type:** Story | **Epic:** XML-EPIC-1 | **Points:** 3 | **Priority:** Medium
- **Labels:** `react`, `frontend`
- **Acceptance Criteria:**
  - [ ] Form validation with user-friendly error messages
  - [ ] Success alert with generated request ID
  - [ ] Error alert for 409 (duplicate) and 422 (validation) responses
  - [ ] Loading spinner during API calls
- **Sub-tasks:**
  - XML-102-1: Add form validation logic with error state management
  - XML-102-2: Create success/error alert components
  - XML-102-3: Add loading spinner and disabled button states

### XML-103 — Integrate frontend with API Gateway
- **Type:** Story | **Epic:** XML-EPIC-1 | **Points:** 3 | **Priority:** Medium
- **Labels:** `react`, `frontend`
- **Acceptance Criteria:**
  - [ ] Vite proxy configured for /api routes
  - [ ] StatusTracker component with auto-polling
  - [ ] RequestHistory table with track buttons
  - [ ] End-to-end flow: Submit → Track → History
- **Sub-tasks:**
  - XML-103-1: Build StatusTracker component with pipeline visualization
  - XML-103-2: Build RequestHistory component with session tracking
  - XML-103-3: Configure Vite proxy to backend services

### XML-111 — Create Validation Service in Spring Boot
- **Type:** Story | **Epic:** XML-EPIC-2 | **Points:** 8 | **Priority:** Critical
- **Labels:** `spring-boot`, `redis`
- **Acceptance Criteria:**
  - [ ] Spring Boot 3.2 project with Web, Validation, Redis, Actuator
  - [ ] POST /api/v1/validate endpoint working
  - [ ] SHA-256 payload hashing
  - [ ] Redis SETNX dedup with 24h TTL
  - [ ] Calls ID Generation Service for Snowflake ID
  - [ ] Fallback ID generation on service failure
  - [ ] Structured error responses (409, 422, 500)
  - [ ] Actuator health endpoint exposed
- **Sub-tasks:**
  - XML-111-1: Create Spring Boot project skeleton (pom.xml, main class)
  - XML-111-2: Add ValidationController with POST /validate
  - XML-111-3: Implement ValidationService with SHA-256 hashing + Redis SETNX
  - XML-111-4: Create DTO models (ValidationRequest, ValidationResult, ValidationStatus)
  - XML-111-5: Add DuplicateRequestException and GlobalExceptionHandler
  - XML-111-6: Configure RedisConfig and RestTemplate beans
  - XML-111-7: Create application.yml with env-var placeholders

### XML-112 — Add request schema validation and error handling
- **Type:** Task | **Epic:** XML-EPIC-2 | **Points:** 3 | **Priority:** High
- **Labels:** `spring-boot`
- **Acceptance Criteria:**
  - [ ] JSR-380 @NotNull on payload field
  - [ ] MethodArgumentNotValidException mapped to 422
  - [ ] Structured error response with field-level messages
  - [ ] All exceptions return JSON with timestamp

### XML-113 — Add Redis dedup lookup using SETNX
- **Type:** Task | **Epic:** XML-EPIC-7 | **Points:** 5 | **Priority:** Critical
- **Labels:** `redis`
- **Acceptance Criteria:**
  - [ ] SHA-256 hash computed from serialized payload JSON
  - [ ] Redis SETNX with key prefix `dedup:` and 24h TTL
  - [ ] Duplicate returns 409 Conflict with clear message
  - [ ] Hash collision rate < 0.001% at 10M requests/day

### XML-114 — Expose validation status endpoint
- **Type:** Task | **Epic:** XML-EPIC-2 | **Points:** 2 | **Priority:** Medium
- **Labels:** `spring-boot`, `redis`
- **Acceptance Criteria:**
  - [ ] GET /api/v1/validate/{requestId}/status endpoint
  - [ ] Status read from Redis with key prefix `status:`
  - [ ] Returns "UNKNOWN" for missing keys

### XML-151 — Create MySQL schema and migration scripts
- **Type:** Story | **Epic:** XML-EPIC-8 | **Points:** 5 | **Priority:** Critical
- **Labels:** `mysql`
- **Acceptance Criteria:**
  - [ ] `requests` table with BIGINT PK, ENUM status, JSON payload
  - [ ] `xml_metadata` table with S3 key, version, checksum
  - [ ] `audit_log` table for all event tracking
  - [ ] Composite indexes on (status, created_at) and (input_hash)
  - [ ] Partitioning hints documented
- **Sub-tasks:**
  - XML-151-1: Create schema.sql with all three tables
  - XML-151-2: Add indexes and foreign key constraints
  - XML-151-3: Add seed data for development
  - XML-151-4: Document partitioning strategy

### XML-152 — Add audit log table and indexes
- **Type:** Task | **Epic:** XML-EPIC-8 | **Points:** 2 | **Priority:** Medium
- **Labels:** `mysql`
- **Acceptance Criteria:**
  - [ ] audit_log table with event_type ENUM
  - [ ] Index on (request_id) for correlation queries
  - [ ] payload_snapshot stored as JSON

---

## Sprint 2 — Core Services (Week 3–4)

> **Goal:** ID Generation, XML Generation, S3 upload, Kafka producer

### XML-121 — Build Snowflake-style ID generation service
- **Type:** Story | **Epic:** XML-EPIC-3 | **Points:** 8 | **Priority:** Critical
- **Labels:** `spring-boot`
- **Acceptance Criteria:**
  - [ ] 64-bit Snowflake IDs: 41-bit timestamp, 5-bit DC, 5-bit machine, 12-bit sequence
  - [ ] Configurable datacenter and machine IDs
  - [ ] Thread-safe synchronized generation
  - [ ] Clock drift protection (waits up to 5ms)
  - [ ] POST /api/v1/ids/generate endpoint
  - [ ] ~4096 IDs/ms throughput per instance
- **Sub-tasks:**
  - XML-121-1: Create Spring Boot project skeleton
  - XML-121-2: Implement SnowflakeIdGenerator with bit-shifting
  - XML-121-3: Add clock drift detection and sequence rollover
  - XML-121-4: Create IdController with generate endpoint
  - XML-121-5: Create IdRequest/IdResponse models

### XML-122 — Add service-level tests for ID uniqueness and concurrency
- **Type:** Task | **Epic:** XML-EPIC-3 | **Points:** 3 | **Priority:** High
- **Labels:** `spring-boot`, `testing`
- **Acceptance Criteria:**
  - [ ] Generate 10,000 IDs — all unique
  - [ ] IDs are monotonically increasing
  - [ ] Concurrent test with 10 threads — no duplicates
  - [ ] Clock drift test verifies exception handling

### XML-131 — Build XML generation service
- **Type:** Story | **Epic:** XML-EPIC-4 | **Points:** 8 | **Priority:** Critical
- **Labels:** `spring-boot`, `s3`, `kafka`
- **Acceptance Criteria:**
  - [ ] POST /api/v1/xml/generate endpoint
  - [ ] JAXB marshalling with fallback to simple XML
  - [ ] S3 upload with date-prefix partitioning
  - [ ] Kafka event published after successful upload
  - [ ] GET /api/v1/xml/{requestId} returns pre-signed S3 URL
- **Sub-tasks:**
  - XML-131-1: Create Spring Boot project with JAXB, S3 SDK, Kafka
  - XML-131-2: Implement XmlGenerationService with JAXB marshalling
  - XML-131-3: Add S3 upload with versioned keys (xml/{date}/{id}_v{n}.xml)
  - XML-131-4: Configure Kafka idempotent producer
  - XML-131-5: Add pre-signed URL generation for downloads

### XML-132 — Add JAXB mapping and XML versioning
- **Type:** Task | **Epic:** XML-EPIC-4 | **Points:** 3 | **Priority:** High
- **Labels:** `spring-boot`
- **Acceptance Criteria:**
  - [ ] JAXB context created for payload classes
  - [ ] Formatted output with UTF-8 encoding
  - [ ] Fallback XML generator for non-JAXB objects
  - [ ] Version included in S3 key and metadata

### XML-133 — Upload XML to S3 bucket
- **Type:** Task | **Epic:** XML-EPIC-9 | **Points:** 5 | **Priority:** High
- **Labels:** `s3`
- **Acceptance Criteria:**
  - [ ] AWS SDK v2 S3Client configured
  - [ ] LocalStack/MinIO support for local dev
  - [ ] Content-Type set to application/xml
  - [ ] Metadata includes requestId, version, generatedAt
  - [ ] Date-prefix partitioning for S3 key

### XML-134 — Publish generated event to Kafka topic
- **Type:** Task | **Epic:** XML-EPIC-5 | **Points:** 5 | **Priority:** High
- **Labels:** `kafka`
- **Acceptance Criteria:**
  - [ ] Kafka producer with acks=all
  - [ ] Idempotent delivery enabled
  - [ ] Snappy compression configured
  - [ ] Request ID used as message key (partition affinity)
  - [ ] Async callback logs partition/offset on success

### XML-141 — Set up Kafka topics, partitions, retention
- **Type:** Task | **Epic:** XML-EPIC-5 | **Points:** 3 | **Priority:** High
- **Labels:** `kafka`
- **Acceptance Criteria:**
  - [ ] `xml-generated` topic with 10 partitions, 3 replicas
  - [ ] Retention: 7 days
  - [ ] Dead-letter topic configured
  - [ ] KRaft mode (no ZooKeeper dependency)

---

## Sprint 3 — End-to-End Flow (Week 5–6)

> **Goal:** Kafka consumer, MySQL persistence, audit logs, full pipeline

### XML-142 — Build consumer service and idempotent processing
- **Type:** Story | **Epic:** XML-EPIC-6 | **Points:** 8 | **Priority:** Critical
- **Labels:** `kafka`, `mysql`, `redis`
- **Acceptance Criteria:**
  - [ ] @KafkaListener consuming from xml-generated topic
  - [ ] 5 concurrent consumers
  - [ ] Redis SETNX idempotency check (consumed: prefix, 7-day TTL)
  - [ ] Duplicate events skipped with warning log
  - [ ] Idempotency key removed on processing failure (allows retry)
  - [ ] Manual offset commit (RECORD ACK mode)
- **Sub-tasks:**
  - XML-142-1: Create Spring Boot project with Kafka, JPA, Redis
  - XML-142-2: Implement XmlConsumerService with @KafkaListener
  - XML-142-3: Add Redis idempotency check in consumer
  - XML-142-4: Configure KafkaConsumerConfig with ErrorHandlingDeserializer
  - XML-142-5: Add trusted packages for JSON deserialization

### XML-143 — Persist request and XML metadata to MySQL
- **Type:** Story | **Epic:** XML-EPIC-6 | **Points:** 5 | **Priority:** Critical
- **Labels:** `mysql`
- **Acceptance Criteria:**
  - [ ] Request JPA entity with lifecycle callbacks
  - [ ] XmlMetadata JPA entity with S3 key
  - [ ] @Transactional processing in consumer
  - [ ] Status updated to PROCESSED after persistence
  - [ ] HikariCP connection pool: 20 max, 5 min idle
- **Sub-tasks:**
  - XML-143-1: Create Request and XmlMetadata JPA entities
  - XML-143-2: Create RequestRepository with custom updateStatus query
  - XML-143-3: Create XmlMetadataRepository with finder methods
  - XML-143-4: Configure HikariCP pool in application.yml

---

## Sprint 4 — Infrastructure & DevOps (Week 7–8)

> **Goal:** Docker, Kubernetes, Helm, Jenkins pipeline

### XML-161 — Containerize all services with Docker
- **Type:** Story | **Epic:** XML-EPIC-10 | **Points:** 5 | **Priority:** High
- **Labels:** `kubernetes`
- **Acceptance Criteria:**
  - [ ] Multi-stage Dockerfiles (maven build → JRE runtime)
  - [ ] Non-root user (appuser)
  - [ ] Health check via wget to /actuator/health
  - [ ] JVM flags: -XX:+UseContainerSupport, -XX:MaxRAMPercentage=75.0
  - [ ] Docker Compose orchestrates all 4 services + infra
- **Sub-tasks:**
  - XML-161-1: Create Dockerfile.validation (multi-stage)
  - XML-161-2: Create Dockerfile.idgen (multi-stage)
  - XML-161-3: Create Dockerfile.xmlgen (multi-stage)
  - XML-161-4: Create Dockerfile.consumer (multi-stage)
  - XML-161-5: Create docker-compose.yml with health checks

### XML-162 — Write Kubernetes manifests
- **Type:** Story | **Epic:** XML-EPIC-10 | **Points:** 8 | **Priority:** High
- **Labels:** `kubernetes`
- **Acceptance Criteria:**
  - [ ] Namespace: xml-pipeline
  - [ ] Secrets for DB credentials, AWS keys, Kafka config
  - [ ] Deployments with readiness/liveness/startup probes
  - [ ] ClusterIP services for internal communication
  - [ ] HPAs with CPU/memory targets
  - [ ] Kong API Gateway with LoadBalancer service
- **Sub-tasks:**
  - XML-162-1: Create namespace.yaml
  - XML-162-2: Create secrets.yaml and configmaps
  - XML-162-3: Create Redis deployment + service
  - XML-162-4: Create Validation Service deploy + service + HPA
  - XML-162-5: Create ID Generation deploy + service + HPA
  - XML-162-6: Create XML Generation deploy + service + configmap + HPA
  - XML-162-7: Create Kafka Consumer deploy + configmap
  - XML-162-8: Create API Gateway (Kong) deployment + LoadBalancer

### XML-163 — Deploy dev environment on Kubernetes
- **Type:** Task | **Epic:** XML-EPIC-10 | **Points:** 3 | **Priority:** Medium
- **Labels:** `kubernetes`
- **Acceptance Criteria:**
  - [ ] kubectl apply deploys full stack
  - [ ] All pods reach Ready state
  - [ ] Port-forward verifies API responses
  - [ ] Rollback procedure documented
- **Sub-tasks:**
  - XML-163-1: Create namespace
  - XML-163-2: Create secrets and config maps
  - XML-163-3: Deploy Redis, MySQL, Kafka
  - XML-163-4: Deploy application services
  - XML-163-5: Verify readiness and liveness probes

### XML-164 — Add Ingress and configs
- **Type:** Task | **Epic:** XML-EPIC-10 | **Points:** 2 | **Priority:** Low
- **Labels:** `kubernetes`
- **Acceptance Criteria:**
  - [ ] Ingress routes /api/* to validation service
  - [ ] TLS termination configured
  - [ ] CORS headers set

### XML-171 — Create Jenkins pipeline
- **Type:** Story | **Epic:** XML-EPIC-11 | **Points:** 8 | **Priority:** High
- **Labels:** `jenkins`
- **Acceptance Criteria:**
  - [ ] 9-stage pipeline: Checkout → Build → Unit Tests → Integration Tests → SonarQube → Docker Build → Push → Deploy → Load Test
  - [ ] Parallel builds for all 4 services
  - [ ] JUnit test reports published
  - [ ] Production approval gate for release branches
  - [ ] Slack notifications on success/failure
- **Sub-tasks:**
  - XML-171-1: Create Jenkinsfile with 9 stages
  - XML-171-2: Configure parallel build stages
  - XML-171-3: Add Docker build + push stages
  - XML-171-4: Add K8s deploy + rollout status
  - XML-171-5: Add production approval input stage

### XML-172 — Add artifact versioning
- **Type:** Task | **Epic:** XML-EPIC-11 | **Points:** 2 | **Priority:** Medium
- **Labels:** `jenkins`
- **Acceptance Criteria:**
  - [ ] Version format: {BUILD_NUMBER}-{git-short-sha}
  - [ ] Docker images tagged with version + latest
  - [ ] Jira ticket extracted from branch name

### XML-173 — Add SonarQube quality gate
- **Type:** Task | **Epic:** XML-EPIC-11 | **Points:** 2 | **Priority:** Medium
- **Labels:** `jenkins`
- **Acceptance Criteria:**
  - [ ] sonar-project.properties configured
  - [ ] Quality gate waits for pass/fail
  - [ ] JaCoCo coverage reports fed to SonarQube

---

## Sprint 5 — Testing & Hardening (Week 9–10)

> **Goal:** Unit tests, integration tests, load tests, observability, release

### XML-181 — Write unit tests
- **Type:** Story | **Epic:** XML-EPIC-12 | **Points:** 5 | **Priority:** High
- **Labels:** `testing`
- **Acceptance Criteria:**
  - [ ] ValidationService: dedup reject, new request accept
  - [ ] SnowflakeIdGenerator: uniqueness (10K), ordering, concurrency
  - [ ] Controller tests with MockMvc
  - [ ] Coverage > 80% on service layer

### XML-182 — Write integration tests with Testcontainers
- **Type:** Story | **Epic:** XML-EPIC-12 | **Points:** 5 | **Priority:** High
- **Labels:** `testing`
- **Acceptance Criteria:**
  - [ ] Real Redis + MySQL containers via Testcontainers
  - [ ] Test: new request validates successfully
  - [ ] Test: duplicate request returns 409
  - [ ] Test: invalid request returns 422
  - [ ] Test: status endpoint returns correct status
  - [ ] @DynamicPropertySource for container ports

### XML-183 — Write load tests with k6
- **Type:** Story | **Epic:** XML-EPIC-12 | **Points:** 5 | **Priority:** High
- **Labels:** `testing`
- **Acceptance Criteria:**
  - [ ] Ramp: 0 → 50 → 200 → 500 → 200 → 0 VUs
  - [ ] Thresholds: p95 < 200ms, error rate < 1%
  - [ ] Custom metrics: validation_duration, validation_errors
  - [ ] Unique payload generation per request
  - [ ] JSON summary output

### XML-184 — Add Prometheus and Grafana
- **Type:** Task | **Epic:** XML-EPIC-12 | **Points:** 3 | **Priority:** Medium
- **Labels:** `testing`
- **Acceptance Criteria:**
  - [ ] Micrometer Prometheus endpoint exposed
  - [ ] Grafana dashboard for request latency, throughput, error rate
  - [ ] Alerting rules for p99 > 500ms and error rate > 5%

### XML-185 — Add centralized logging
- **Type:** Task | **Epic:** XML-EPIC-12 | **Points:** 3 | **Priority:** Medium
- **Labels:** `testing`
- **Acceptance Criteria:**
  - [ ] Structured JSON logging (requestId, traceId)
  - [ ] ELK stack configuration documented
  - [ ] Correlation ID propagated across services

---

## Story Point Summary

| Sprint | Stories/Tasks | Total Points | Goal |
|--------|-------------|-------------|------|
| Sprint 1 | 8 tickets | 33 points | Foundation |
| Sprint 2 | 7 tickets | 35 points | Core Services |
| Sprint 3 | 2 tickets | 13 points | End-to-End |
| Sprint 4 | 7 tickets | 30 points | DevOps |
| Sprint 5 | 5 tickets | 21 points | Hardening |
| **Total** | **29 tickets** | **132 points** | — |

---

## Labels Reference

| Label | Services Affected |
|-------|------------------|
| `react` | Frontend |
| `spring-boot` | All backend services |
| `kafka` | XML Gen, Consumer |
| `redis` | Validation, Consumer |
| `mysql` | Consumer |
| `s3` | XML Gen |
| `kubernetes` | All |
| `jenkins` | CI/CD |
| `testing` | All |
