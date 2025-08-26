package com.saga.lock.controller;

import com.saga.lock.dto.RedisHoldDto;
import com.saga.lock.dto.ReleaseHoldDto;
import com.saga.lock.exception.HoldQuantityException;
import com.saga.lock.service.RedisHoldService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class SoftLockController {

    private final RedisHoldService redisHoldService;

    @PostMapping("/hold")
    public ResponseEntity<?> createHold(@RequestBody RedisHoldDto redisHoldDto) {
        String res = redisHoldService.tryHold(
                    redisHoldDto.getResourceType(),
                    redisHoldDto.getResourceId(),
                    redisHoldDto.getActor(),
                    redisHoldDto.getQty(),
                    redisHoldDto.getProvider(),
                    redisHoldDto.getDuration()
                );
        if (!res.isEmpty()) {
            return new ResponseEntity<>(Map.of("success", true, "key", res), HttpStatus.OK);
        } else {
            throw new HoldQuantityException("Run out of resource with id: " + redisHoldDto.getResourceId());
        }
    }

    @DeleteMapping("/hold/release")
    public ResponseEntity<Void> releaseHold(@RequestBody ReleaseHoldDto releaseHoldDto) {
        try {
            redisHoldService.releaseHold(releaseHoldDto.getResourceType(), releaseHoldDto.getResourceId(), releaseHoldDto.getActor());
            return new ResponseEntity<>(HttpStatus.OK);
        } catch (Exception exception) {
            throw new HoldQuantityException("Error with release hold with resource id:  " + releaseHoldDto.getResourceId());
        }
    }

}
