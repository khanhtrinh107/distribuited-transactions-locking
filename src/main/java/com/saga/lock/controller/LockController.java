package com.saga.lock.controller;


import com.saga.lock.dto.CasUpdateDto;
import com.saga.lock.dto.LockDto;
import com.saga.lock.dto.ReleaseLockDto;
import com.saga.lock.dto.reponse.AcquireLockDto;
import com.saga.lock.entity.ResourceVersion;
import com.saga.lock.service.LockService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.Duration;

@RestController
@RequestMapping("/api/locks")
@RequiredArgsConstructor
public class LockController {
    private final LockService lockService;

    @PostMapping("/acquire")
    public ResponseEntity<AcquireLockDto> acquire(@RequestBody LockDto dto) {
        Duration ttl = dto.getTtlSeconds() == null ? null : Duration.ofSeconds(dto.getTtlSeconds());
        lockService.acquireLock(dto.getResourceType(), dto.getResourceId(), dto.getActorId(),
                dto.getActorType(), dto.getLockReason(), ttl);
        lockService.takeSnapshot(
                dto.getResourceType(),
                dto.getResourceId(),
                dto.getActorId(),
                "global",
                1L,
                null
                );
        ResourceVersion resourceVersion = lockService.createOrIncrementVersion(dto.getResourceType(), dto.getResourceId(), dto.getActorId(), null);
        AcquireLockDto acquireLock = AcquireLockDto.builder()
                .resourceVersion(resourceVersion.getCurrentVersion())
                .resourceId(dto.getResourceId())
                .resourceType(dto.getResourceType())
                .actorId(dto.getActorId())
                .build();
        return ResponseEntity.ok(acquireLock);
    }

    @PostMapping("/release")
    public ResponseEntity<?> release(@RequestBody ReleaseLockDto dto) {
        lockService.releaseLock(dto.getResourceType(), dto.getResourceId(), dto.getActorId());
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/cas-update")
    public ResponseEntity<ResourceVersion> casUpdate(@Valid @RequestBody CasUpdateDto dto) {
        var version = lockService.casUpdate(dto.getResourceType(), dto.getResourceId(),
                dto.getExpectedVersion(), dto.getUpdatedBy(), dto.getDataHash());
        return ResponseEntity.ok(version);
    }

    @PostMapping("/version/increment")
    public ResponseEntity<ResourceVersion> incrementVersion(@Valid @RequestBody CasUpdateDto dto) {
        var version = lockService.createOrIncrementVersion(dto.getResourceType(),
                dto.getResourceId(), dto.getUpdatedBy(), dto.getDataHash());
        return ResponseEntity.ok(version);
    }
}
