package com.pipeline.idgen.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class IdResponse {
    private long id;
    private Instant generatedAt;
    private long datacenterId;
    private long machineId;
}
