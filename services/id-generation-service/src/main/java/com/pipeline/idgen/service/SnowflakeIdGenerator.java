package com.pipeline.idgen.service;

import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

/**
 * Snowflake ID Generator — generates unique, time-ordered 64-bit IDs.
 *
 * Bit layout (64 bits total):
 *   - 1 bit:  sign (always 0)
 *   - 41 bits: timestamp (milliseconds since custom epoch — ~69 years)
 *   - 5 bits:  datacenter ID (0-31)
 *   - 5 bits:  machine ID (0-31)
 *   - 12 bits: sequence number (0-4095 per millisecond)
 *
 * This allows ~4096 IDs per millisecond per machine.
 */
@Slf4j
@Component
public class SnowflakeIdGenerator {

    // Custom epoch: January 1, 2021 00:00:00 UTC
    private static final long EPOCH = 1609459200000L;

    // Bit lengths
    private static final long DATACENTER_BITS = 5L;
    private static final long MACHINE_BITS = 5L;
    private static final long SEQUENCE_BITS = 12L;

    // Max values
    private static final long MAX_DATACENTER_ID = ~(-1L << DATACENTER_BITS); // 31
    private static final long MAX_MACHINE_ID = ~(-1L << MACHINE_BITS);       // 31
    private static final long MAX_SEQUENCE = ~(-1L << SEQUENCE_BITS);         // 4095

    // Bit shifts
    private static final long MACHINE_SHIFT = SEQUENCE_BITS;
    private static final long DATACENTER_SHIFT = SEQUENCE_BITS + MACHINE_BITS;
    private static final long TIMESTAMP_SHIFT = SEQUENCE_BITS + MACHINE_BITS + DATACENTER_BITS;

    private final long datacenterId;
    private final long machineId;
    private long sequence = 0L;
    private long lastTimestamp = -1L;

    public SnowflakeIdGenerator(
            @Value("${snowflake.datacenter-id:1}") long datacenterId,
            @Value("${snowflake.machine-id:1}") long machineId) {

        if (datacenterId > MAX_DATACENTER_ID || datacenterId < 0) {
            throw new IllegalArgumentException(
                    "Datacenter ID must be between 0 and " + MAX_DATACENTER_ID);
        }
        if (machineId > MAX_MACHINE_ID || machineId < 0) {
            throw new IllegalArgumentException(
                    "Machine ID must be between 0 and " + MAX_MACHINE_ID);
        }

        this.datacenterId = datacenterId;
        this.machineId = machineId;

        log.info("SnowflakeIdGenerator initialized: datacenterId={}, machineId={}",
                datacenterId, machineId);
    }

    /**
     * Generates the next unique Snowflake ID.
     * Thread-safe via synchronization.
     *
     * @return A unique 64-bit long ID
     * @throws RuntimeException if clock moves backwards
     */
    public synchronized long nextId() {
        long timestamp = System.currentTimeMillis();

        // Guard against clock moving backwards
        if (timestamp < lastTimestamp) {
            long offset = lastTimestamp - timestamp;
            if (offset <= 5) {
                // Small drift — wait it out
                try {
                    Thread.sleep(offset << 1);
                    timestamp = System.currentTimeMillis();
                    if (timestamp < lastTimestamp) {
                        throw new RuntimeException(
                                "Clock moved backwards by " + (lastTimestamp - timestamp) + "ms");
                    }
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Thread interrupted while waiting for clock sync", e);
                }
            } else {
                throw new RuntimeException(
                        "Clock moved backwards by " + offset + "ms. Refusing to generate ID.");
            }
        }

        if (timestamp == lastTimestamp) {
            // Same millisecond — increment sequence
            sequence = (sequence + 1) & MAX_SEQUENCE;
            if (sequence == 0) {
                // Sequence exhausted — wait for next millisecond
                timestamp = waitForNextMillis(lastTimestamp);
            }
        } else {
            // New millisecond — reset sequence
            sequence = 0L;
        }

        lastTimestamp = timestamp;

        return ((timestamp - EPOCH) << TIMESTAMP_SHIFT)
                | (datacenterId << DATACENTER_SHIFT)
                | (machineId << MACHINE_SHIFT)
                | sequence;
    }

    /**
     * Returns the datacenter ID configured for this generator.
     */
    public long getDatacenterId() {
        return datacenterId;
    }

    /**
     * Returns the machine ID configured for this generator.
     */
    public long getMachineId() {
        return machineId;
    }

    /**
     * Blocks until the next millisecond.
     */
    private long waitForNextMillis(long lastTimestamp) {
        long timestamp = System.currentTimeMillis();
        while (timestamp <= lastTimestamp) {
            timestamp = System.currentTimeMillis();
        }
        return timestamp;
    }
}
