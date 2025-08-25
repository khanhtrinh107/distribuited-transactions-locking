package com.saga.lock.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class HoldDto {
    @NotBlank
    private String resourceType;

    @NotBlank
    private String resourceId;

    private String contextId;

    private String payload;

    private Long ttlSeconds; // required when creating a hold
}