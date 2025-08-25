package com.saga.lock.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Data;

@Data
public class LockDto {

    @NotBlank
    private String resourceType;

    @NotBlank
    private String resourceId;

    @NotBlank
    private String actorId;

    @NotBlank
    private String actorType;

    private String lockReason;

    /**
     * Lock TTL in seconds (optional).
     * If null, the lock will be considered "infinite" until released.
     */
    private Long ttlSeconds;
}
