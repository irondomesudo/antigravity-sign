-- ============================================================
-- XML Pipeline — MySQL Schema
-- ============================================================
-- Tables: requests, xml_metadata, audit_log
-- Optimized with indexes, foreign keys, and partitioning hints
-- ============================================================

CREATE DATABASE IF NOT EXISTS xml_pipeline
    DEFAULT CHARACTER SET utf8mb4
    DEFAULT COLLATE utf8mb4_unicode_ci;

USE xml_pipeline;

-- ============================================================
-- 1. requests — Core request tracking
-- ============================================================
CREATE TABLE requests (
    id              BIGINT          NOT NULL COMMENT 'Snowflake-generated unique ID',
    input_hash      VARCHAR(64)     NOT NULL COMMENT 'SHA-256 hash of input payload',
    status          ENUM('PENDING', 'VALIDATING', 'PROCESSING', 'PROCESSED', 'FAILED')
                                    NOT NULL DEFAULT 'PENDING',
    service_tag     VARCHAR(100)    DEFAULT NULL COMMENT 'Originating service identifier',
    payload         JSON            DEFAULT NULL COMMENT 'Original validated payload',
    error_message   TEXT            DEFAULT NULL COMMENT 'Error details if FAILED',
    retry_count     INT             NOT NULL DEFAULT 0,
    created_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    updated_at      DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3) ON UPDATE CURRENT_TIMESTAMP(3),

    PRIMARY KEY (id),
    UNIQUE INDEX idx_input_hash (input_hash),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at),
    INDEX idx_status_created (status, created_at)
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Core request tracking table — Snowflake IDs, dedup via input_hash';

-- Partitioning hint (apply for production with 50M+ rows/year):
-- ALTER TABLE requests PARTITION BY RANGE (UNIX_TIMESTAMP(created_at)) (
--     PARTITION p2026_q1 VALUES LESS THAN (UNIX_TIMESTAMP('2026-04-01')),
--     PARTITION p2026_q2 VALUES LESS THAN (UNIX_TIMESTAMP('2026-07-01')),
--     PARTITION p2026_q3 VALUES LESS THAN (UNIX_TIMESTAMP('2026-10-01')),
--     PARTITION p2026_q4 VALUES LESS THAN (UNIX_TIMESTAMP('2027-01-01')),
--     PARTITION p_future VALUES LESS THAN MAXVALUE
-- );

-- ============================================================
-- 2. xml_metadata — Tracks generated XML files in S3
-- ============================================================
CREATE TABLE xml_metadata (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    request_id      BIGINT          NOT NULL COMMENT 'FK to requests.id',
    s3_key          VARCHAR(512)    NOT NULL COMMENT 'S3 object key for XML file',
    s3_bucket       VARCHAR(128)    NOT NULL DEFAULT 'xml-storage-bucket',
    version         INT             NOT NULL DEFAULT 1 COMMENT 'XML schema version',
    content_type    VARCHAR(50)     NOT NULL DEFAULT 'application/xml',
    file_size_bytes BIGINT          DEFAULT NULL,
    checksum        VARCHAR(64)     DEFAULT NULL COMMENT 'MD5 checksum of XML content',
    generated_at    DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),

    PRIMARY KEY (id),
    INDEX idx_request_id (request_id),
    UNIQUE INDEX idx_s3_key (s3_key),
    INDEX idx_generated_at (generated_at),
    INDEX idx_version (version),

    CONSTRAINT fk_xml_request
        FOREIGN KEY (request_id) REFERENCES requests(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='XML file metadata — tracks S3 locations and versions';

-- ============================================================
-- 3. audit_log — Immutable event trail
-- ============================================================
CREATE TABLE audit_log (
    id              BIGINT          NOT NULL AUTO_INCREMENT,
    request_id      BIGINT          NOT NULL COMMENT 'FK to requests.id',
    event_type      VARCHAR(50)     NOT NULL COMMENT 'e.g. VALIDATION_STARTED, XML_GENERATED, CONSUMED',
    service_name    VARCHAR(100)    NOT NULL COMMENT 'Service that emitted the event',
    event_status    ENUM('SUCCESS', 'FAILURE', 'SKIPPED')
                                    NOT NULL DEFAULT 'SUCCESS',
    timestamp       DATETIME(3)     NOT NULL DEFAULT CURRENT_TIMESTAMP(3),
    duration_ms     INT             DEFAULT NULL COMMENT 'Processing duration in milliseconds',
    payload_snapshot JSON           DEFAULT NULL COMMENT 'Snapshot of relevant data at event time',
    metadata        JSON            DEFAULT NULL COMMENT 'Additional context (partition, offset, etc.)',
    trace_id        VARCHAR(64)     DEFAULT NULL COMMENT 'Distributed tracing correlation ID',

    PRIMARY KEY (id),
    INDEX idx_request_id (request_id),
    INDEX idx_event_type (event_type),
    INDEX idx_timestamp (timestamp),
    INDEX idx_service_name (service_name),
    INDEX idx_trace_id (trace_id),

    CONSTRAINT fk_audit_request
        FOREIGN KEY (request_id) REFERENCES requests(id)
        ON DELETE RESTRICT
        ON UPDATE CASCADE
) ENGINE=InnoDB
  DEFAULT CHARSET=utf8mb4
  COLLATE=utf8mb4_unicode_ci
  COMMENT='Immutable audit trail — every event across all services';

-- ============================================================
-- 4. Seed data for development
-- ============================================================
INSERT INTO requests (id, input_hash, status, service_tag, created_at) VALUES
    (92834729374, 'a1b2c3d4e5f6a7b8c9d0e1f2a3b4c5d6e7f8a9b0c1d2e3f4a5b6c7d8e9f0a1b2', 'PROCESSED', 'validation-service', NOW()),
    (92834729375, 'x1y2z3a4b5c6d7e8f9g0h1i2j3k4l5m6n7o8p9q0r1s2t3u4v5w6x7y8z9a0b1c2', 'PROCESSING', 'validation-service', NOW());

INSERT INTO xml_metadata (request_id, s3_key, version, file_size_bytes, generated_at) VALUES
    (92834729374, 'xml/2026-04-29/92834729374_v1.xml', 1, 2048, NOW());

INSERT INTO audit_log (request_id, event_type, service_name, event_status, duration_ms) VALUES
    (92834729374, 'VALIDATION_STARTED', 'validation-service', 'SUCCESS', 12),
    (92834729374, 'ID_GENERATED', 'id-generation-service', 'SUCCESS', 3),
    (92834729374, 'XML_GENERATED', 'xml-generation-service', 'SUCCESS', 45),
    (92834729374, 'KAFKA_PUBLISHED', 'xml-generation-service', 'SUCCESS', 8),
    (92834729374, 'CONSUMED', 'kafka-consumer-service', 'SUCCESS', 22);
