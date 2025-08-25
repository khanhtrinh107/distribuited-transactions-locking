package com.saga.lock.dto;

import jakarta.validation.constraints.NotBlank;
import lombok.Data;

@Data
public class CasUpdateDto {
    @NotBlank
    private String resourceType;

    @NotBlank
    private String resourceId;

    private long expectedVersion;

    @NotBlank
    private String updatedBy;

    private String dataHash;
}
