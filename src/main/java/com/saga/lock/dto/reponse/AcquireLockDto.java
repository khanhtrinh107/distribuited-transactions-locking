package com.saga.lock.dto.reponse;


import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class AcquireLockDto {
    private String resourceType;
    private String resourceId;
    private long resourceVersion;
    private String actorId;
}
