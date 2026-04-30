package com.pipeline.consumer.repository;

import com.pipeline.consumer.model.XmlMetadata;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for the 'xml_metadata' table.
 */
@Repository
public interface XmlMetadataRepository extends JpaRepository<XmlMetadata, Long> {

    /**
     * Finds all XML metadata for a given request.
     */
    List<XmlMetadata> findByRequestId(Long requestId);

    /**
     * Finds XML metadata by S3 key.
     */
    XmlMetadata findByS3Key(String s3Key);
}
