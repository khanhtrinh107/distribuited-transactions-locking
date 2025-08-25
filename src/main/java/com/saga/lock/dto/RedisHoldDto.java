package com.saga.lock.dto;

import lombok.Data;

import java.time.Duration;

@Data
public class RedisHoldDto {
    private String resourceId;
    private String resourceType;
    private String actor;
    private int qty;
    private ResourceProvider provider;
    private Duration duration;
}
