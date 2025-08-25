package com.saga.lock.service;

import com.saga.lock.entity.ResourceSnapshot;
import com.saga.lock.entity.ResourceVersion;
import com.saga.lock.entity.SemanticLock;
import com.saga.lock.exception.LockConflictException;
import com.saga.lock.exception.NotFoundException;
import com.saga.lock.repository.ResourceSnapshotRepository;
import com.saga.lock.repository.ResourceVersionRepository;
import com.saga.lock.repository.SemanticLockRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.time.Instant;
import java.util.Optional;
import java.util.UUID;

@Service
public class LockService {

    private final SemanticLockRepository lockRepo;
    private final ResourceVersionRepository versionRepo;
    private final ResourceSnapshotRepository snapshotRepo;

    public LockService(SemanticLockRepository lockRepo,
                       ResourceVersionRepository versionRepo,
                       ResourceSnapshotRepository snapshotRepo) {
        this.lockRepo = lockRepo;
        this.versionRepo = versionRepo;
        this.snapshotRepo = snapshotRepo;
    }

    @Transactional
    public void acquireLock(String resourceType, String resourceId, String actorId, String actorType,
                            String reason, Duration ttl) {
        Optional<SemanticLock> existing = lockRepo.findByResourceTypeAndResourceId(resourceType, resourceId);
        Instant now = Instant.now();
        if (existing.isPresent()) {
            SemanticLock e = existing.get();
            // expired? then we can steal
            if (e.getExpiresAt() != null && e.getExpiresAt().isBefore(now)) {
                lockRepo.delete(e);
            } else {
                throw new LockConflictException("Resource already locked by " + e.getLockedById());
            }
        }

        SemanticLock lock = SemanticLock.builder()
                .lockId(UUID.randomUUID())
                .resourceType(resourceType)
                .resourceId(resourceId)
                .lockedById(actorId)
                .lockedByType(actorType)
                .lockReason(reason)
                .lockedAt(now)
                .expiresAt(ttl == null ? null : now.plus(ttl))
                .build();

        lockRepo.save(lock);
    }

    @Transactional
    public void releaseLock(String resourceType, String resourceId, String actorId) {
        Optional<SemanticLock> existing = lockRepo.findByResourceTypeAndResourceId(resourceType, resourceId);
        if (existing.isEmpty()) throw new NotFoundException("No lock found");
        SemanticLock lock = existing.get();
        if (!lock.getLockedById().equals(actorId)) {
            // you may allow force release
            throw new LockConflictException("Lock owned by different actor");
        }
        lockRepo.delete(lock);
    }

    // Snapshot / version tracking
    @Transactional
    public void takeSnapshot(String resourceType, String resourceId, String actorId, String contextId, long snapshotVersion, String dataHash) {
        ResourceSnapshot snap = ResourceSnapshot.builder()
                .snapshotId(UUID.randomUUID())
                .resourceType(resourceType)
                .resourceId(resourceId)
                .actorId(actorId)
                .snapshotVersion(snapshotVersion)
                .contextId(contextId)
                .takenAt(Instant.now())
                .dataHash(dataHash)
                .build();
        snapshotRepo.save(snap);
    }

    @Transactional
    public ResourceVersion createOrIncrementVersion(String resourceType, String resourceId, String updatedBy, String dataHash) {
        // crude upsert: read, if absent create with version=1 else ++
        Optional<ResourceVersion> maybe = versionRepo.findByResourceTypeAndResourceId(resourceType, resourceId);
        ResourceVersion v;
        if (maybe.isEmpty()) {
            v = ResourceVersion.builder()
                    .versionId(UUID.randomUUID())
                    .resourceType(resourceType)
                    .resourceId(resourceId)
                    .currentVersion(1L)
                    .dataHash(dataHash)
                    .updatedBy(updatedBy)
                    .updatedAt(Instant.now())
                    .build();
        } else {
            v = maybe.get();
            v.setCurrentVersion(v.getCurrentVersion() + 1);
            v.setDataHash(dataHash);
            v.setUpdatedBy(updatedBy);
            v.setUpdatedAt(Instant.now());
        }
        return versionRepo.save(v);
    }

    /**
     * Compare-and-swap update: require that client's snapshotVersion == currentVersion
     */
    @Transactional
    public ResourceVersion casUpdate(String resourceType, String resourceId, long expectedVersion, String updatedBy, String dataHash) {
        ResourceVersion v = versionRepo.findByResourceTypeAndResourceId(resourceType, resourceId)
                .orElseThrow(() -> new NotFoundException("ResourceVersion not found"));

        if (v.getCurrentVersion() != expectedVersion) {
            throw new LockConflictException("version mismatch: expected " + expectedVersion + " but was " + v.getCurrentVersion());
        }
        v.setCurrentVersion(v.getCurrentVersion() + 1);
        v.setUpdatedAt(Instant.now());
        v.setUpdatedBy(updatedBy);
        v.setDataHash(dataHash);
        return versionRepo.save(v);
    }
}