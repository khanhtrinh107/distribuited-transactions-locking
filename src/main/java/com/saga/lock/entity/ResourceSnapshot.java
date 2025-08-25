package com.saga.lock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resource_version_snapshot")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceSnapshot {
    @Id
    @Column(name = "snapshot_id", nullable = false)
    private UUID snapshotId;

    @Column(name = "resource_type", nullable = false)
    private String resourceType;

    @Column(name = "resource_id", nullable = false)
    private String resourceId;

    @Column(name = "actor_id")
    private String actorId;

    @Column(name = "snapshot_version")
    private long snapshotVersion;

    @Column(name = "taken_at")
    private Instant takenAt;

    @Column(name = "context_id")
    private String contextId;

    @Column(name = "data_hash", columnDefinition = "text")
    private String dataHash;
}
