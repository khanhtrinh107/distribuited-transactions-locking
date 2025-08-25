package com.saga.lock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "semantic_lock", uniqueConstraints = {
        @UniqueConstraint(name = "ux_lock_unique", columnNames = {"resource_type", "resource_id"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class SemanticLock {
    @Id
    @Column(name = "lock_id", nullable = false)
    private UUID lockId;

    @Column(name = "resource_type", nullable = false)
    private String resourceType;

    @Column(name = "resource_id", nullable = false)
    private String resourceId;

    @Column(name = "locked_by_id")
    private String lockedById;

    @Column(name = "locked_by_type")
    private String lockedByType;

    @Column(name = "lock_reason", columnDefinition = "text")
    private String lockReason;

    @Column(name = "locked_at")
    private Instant lockedAt;

    @Column(name = "expires_at")
    private Instant expiresAt;
}