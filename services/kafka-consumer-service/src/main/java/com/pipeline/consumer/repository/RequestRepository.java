package com.pipeline.consumer.repository;

import com.pipeline.consumer.model.Request;
import com.pipeline.consumer.model.RequestStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * JPA repository for the 'requests' table.
 */
@Repository
public interface RequestRepository extends JpaRepository<Request, Long> {

    /**
     * Updates the status of a request by ID.
     */
    @Modifying
    @Query("UPDATE Request r SET r.status = :status, r.updatedAt = CURRENT_TIMESTAMP WHERE r.id = :id")
    int updateStatus(@Param("id") Long id, @Param("status") RequestStatus status);

    /**
     * Finds requests by status.
     */
    List<Request> findByStatus(RequestStatus status);

    /**
     * Finds a request by its input hash.
     */
    Request findByInputHash(String inputHash);
}
