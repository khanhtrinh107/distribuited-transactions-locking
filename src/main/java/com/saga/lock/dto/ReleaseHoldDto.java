package com.saga.lock.dto;

import lombok.Data;

@Data
public class ReleaseHoldDto {
    private String resourceId;
    private String resourceType;
    private String actor;
}
