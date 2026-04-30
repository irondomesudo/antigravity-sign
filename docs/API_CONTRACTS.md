# API Contracts

> Complete REST API documentation for all XML Pipeline services.

---

## Base URLs

| Service | Local URL | K8s Internal |
|---------|----------|--------------|
| Validation | `http://localhost:8081` | `http://validation-service:8080` |
| ID Generation | `http://localhost:8082` | `http://id-generation-service:8080` |
| XML Generation | `http://localhost:8083` | `http://xml-generation-service:8080` |
| API Gateway | `http://localhost:8000` | `http://api-gateway:80` |

---

## Validation Service

### POST /api/v1/validate

Validates input payload, performs dedup check, and generates a unique ID.

**Request**

```http
POST /api/v1/validate HTTP/1.1
Content-Type: application/json

{
  "inputHash": "optional-client-hash",
  "payload": {
    "name": "John Doe",
    "transactionType": "PAYMENT",
    "amount": 1500.00,
    "currency": "USD"
  },
  "serviceTag": "react-frontend"
}
```

**Response — 200 OK**

```json
{
  "requestId": 92834729374,
  "hash": "a1b2c3d4e5f6...",
  "status": "VALID",
  "valid": true
}
```

**Error Responses**

| Status | Condition | Body |
|--------|-----------|------|
| 409 Conflict | Duplicate payload hash in Redis | `{ "error": "DUPLICATE_REQUEST", "message": "..." }` |
| 422 Unprocessable | JSR-380 validation failure | `{ "error": "VALIDATION_FAILED", "message": "..." }` |
| 500 Internal | Unexpected server error | `{ "error": "INTERNAL_ERROR", "message": "..." }` |

### GET /api/v1/validate/{requestId}/status

Returns the current processing status of a request.

**Response — 200 OK**

```json
{
  "requestId": 92834729374,
  "status": "PROCESSED"
}
```

**Possible Status Values:** `VALID`, `PROCESSING`, `PROCESSED`, `FAILED`, `UNKNOWN`

---

## ID Generation Service

### POST /api/v1/ids/generate

Generates a unique Snowflake ID.

**Request**

```json
{
  "serviceTag": "validation-service"
}
```

**Response — 200 OK**

```json
{
  "id": 92834729374,
  "generatedAt": "2026-04-29T15:30:00Z",
  "datacenterId": 1,
  "machineId": 5
}
```

---

## XML Generation Service

### POST /api/v1/xml/generate

Generates XML from validated payload, uploads to S3, and publishes Kafka event.

**Request**

```json
{
  "requestId": 92834729374,
  "validatedPayload": {
    "name": "John Doe",
    "transactionType": "PAYMENT",
    "amount": 1500.00,
    "currency": "USD"
  },
  "version": 1
}
```

**Response — 200 OK**

```json
{
  "s3Key": "xml/2026-04-29/92834729374_v1.xml",
  "xmlVersion": 1,
  "generatedAt": "2026-04-29T15:30:00Z"
}
```

### GET /api/v1/xml/{requestId}

Returns a pre-signed S3 URL for downloading the generated XML.

**Response — 200 OK**

```json
{
  "requestId": 92834729374,
  "downloadUrl": "https://s3.amazonaws.com/xml-storage-bucket/...",
  "expiresIn": "1 hour"
}
```

---

## Kafka Consumer (Internal)

No HTTP endpoints. Consumes from Kafka topic `xml-generated`.

### Event Schema

```json
{
  "requestId": 92834729374,
  "s3Key": "xml/2026-04-29/92834729374_v1.xml",
  "version": 1,
  "generatedAt": "2026-04-29T15:30:00Z"
}
```

### Consumer Config

| Property | Value |
|----------|-------|
| Topic | `xml-generated` |
| Group ID | `xml-consumer-group` |
| Concurrency | 5 threads |
| Auto-commit | Disabled (manual ACK) |
| Idempotency | Redis SETNX with 7-day TTL |

---

## Common Headers

| Header | Description |
|--------|-------------|
| `Content-Type` | `application/json` |
| `X-Request-ID` | Distributed tracing correlation ID |
| `Authorization` | `Bearer {JWT}` (via API Gateway) |

## Rate Limiting (API Gateway)

| Tier | Limit |
|------|-------|
| Default | 100 req/min |
| Premium | 1000 req/min |
| Internal | Unlimited |
