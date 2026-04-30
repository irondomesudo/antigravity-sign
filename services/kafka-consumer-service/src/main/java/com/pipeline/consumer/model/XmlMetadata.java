package com.pipeline.consumer.model;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

/**
 * JPA entity for the 'xml_metadata' table.
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
@Entity
@Table(name = "xml_metadata")
public class XmlMetadata {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(name = "s3_key", nullable = false, unique = true, length = 512)
    private String s3Key;

    @Column(name = "s3_bucket", nullable = false, length = 128)
    @Builder.Default
    private String s3Bucket = "xml-storage-bucket";

    @Column(nullable = false)
    @Builder.Default
    private int version = 1;

    @Column(name = "content_type", nullable = false, length = 50)
    @Builder.Default
    private String contentType = "application/xml";

    @Column(name = "file_size_bytes")
    private Long fileSizeBytes;

    @Column(length = 64)
    private String checksum;

    @Column(name = "generated_at", nullable = false)
    private Instant generatedAt;
}
