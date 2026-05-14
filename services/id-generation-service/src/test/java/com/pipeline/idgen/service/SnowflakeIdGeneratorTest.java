package com.pipeline.idgen.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import java.util.HashSet;
import java.util.Set;
import java.util.concurrent.*;
import static org.junit.jupiter.api.Assertions.*;

class SnowflakeIdGeneratorTest {
    private SnowflakeIdGenerator generator;

    @BeforeEach
    void setUp() { generator = new SnowflakeIdGenerator(1, 1); }

    @Test @DisplayName("IDs should be positive")
    void shouldGeneratePositiveIds() {
        for (int i = 0; i < 100; i++) assertTrue(generator.nextId() > 0);
    }

    @Test @DisplayName("IDs should be unique")
    void shouldGenerateUniqueIds() {
        Set<Long> ids = new HashSet<>();
        for (int i = 0; i < 10_000; i++) assertTrue(ids.add(generator.nextId()));
    }

    @Test @DisplayName("IDs should be time-ordered")
    void shouldBeTimeOrdered() {
        long id1 = generator.nextId(), id2 = generator.nextId();
        assertTrue(id2 >= id1);
    }

    @Test @DisplayName("Concurrent uniqueness")
    void shouldHandleConcurrency() throws Exception {
        Set<Long> ids = ConcurrentHashMap.newKeySet();
        ExecutorService exec = Executors.newFixedThreadPool(8);
        CountDownLatch latch = new CountDownLatch(8);
        for (int t = 0; t < 8; t++) exec.submit(() -> {
            try { for (int i = 0; i < 1000; i++) ids.add(generator.nextId()); }
            finally { latch.countDown(); }
        });
        assertTrue(latch.await(10, TimeUnit.SECONDS));
        assertEquals(8000, ids.size());
        exec.shutdown();
    }

    @Test @DisplayName("Reject invalid datacenter ID")
    void rejectBadDatacenter() {
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(32, 1));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(-1, 1));
    }

    @Test @DisplayName("Reject invalid machine ID")
    void rejectBadMachine() {
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(1, 32));
        assertThrows(IllegalArgumentException.class, () -> new SnowflakeIdGenerator(1, -1));
    }

    @Test @DisplayName("Boundary IDs accepted")
    void acceptBoundary() {
        assertDoesNotThrow(() -> new SnowflakeIdGenerator(0, 0));
        assertDoesNotThrow(() -> new SnowflakeIdGenerator(31, 31));
    }

    @Test @DisplayName("Getters work")
    void gettersWork() {
        var gen = new SnowflakeIdGenerator(5, 10);
        assertEquals(5, gen.getDatacenterId());
        assertEquals(10, gen.getMachineId());
    }
}
