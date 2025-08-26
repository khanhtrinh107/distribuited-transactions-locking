package com.saga.lock.dto;

import lombok.Data;

@Data
public class ReleaseLockDto {
    private String resourceId;
    private String resourceType;
    private String actorId;
}
