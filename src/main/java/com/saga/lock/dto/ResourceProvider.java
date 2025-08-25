package com.saga.lock.dto;

import lombok.Data;

@Data
public class ResourceProvider {
    private String resourceType;
    private int capacity;
}
