package com.saga.lock.service;

import com.saga.lock.dto.ResourceProvider;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class RedisHoldService {

    private final RedisTemplate<String, String> redisTemplate;

    public String tryHold(String resourceType, String resourceId, String actor, int qty,
                            ResourceProvider provider, Duration ttl) {
        String redisKey = getKey(resourceType, resourceId);
        int totalHold = redisTemplate.opsForHash()
                .values(redisKey)
                .stream().mapToInt(v -> Integer.parseInt(v.toString()))
                .sum();

        int capacity = provider.getCapacity();

        if (capacity - totalHold >= qty) {
            String field = actor + "|" + UUID.randomUUID();
            redisTemplate.opsForHash().put(redisKey, field, String.valueOf(qty));
            redisTemplate.expire(redisKey, ttl);
            return field;
        }
        return "";
    }

    public void releaseHold(String resourceType, String resourceId, String actor) {
        String redisKey = getKey(resourceType, resourceId);
        redisTemplate.opsForHash().delete(redisKey, actor);
    }

    private static String getKey(String resourceType, String resourceId) {
        return "ttl:" + resourceType + ":" + resourceId;
    }
}