package com.saga.lock.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class SnapshotDto {
    @NotBlank
    private String resourceType;

    @NotBlank
    private String resourceId;

    @NotBlank
    private String actorId;

    private String contextId;

    private long snapshotVersion;

    private String dataHash;
}
