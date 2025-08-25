package com.saga.lock.entity;

import jakarta.persistence.*;
import lombok.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "resource_version", indexes = {
        @Index(name = "idx_resource_type_id", columnList = "resource_type,resource_id")
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class ResourceVersion {
    @Id
    @Column(name = "version_id", nullable = false)
    private UUID versionId;

    @Column(name = "resource_type", nullable = false)
    private String resourceType;

    @Column(name = "resource_id", nullable = false)
    private String resourceId;

    @Column(name = "current_version")
    private long currentVersion;

    @Column(name = "data_hash", columnDefinition = "text")
    private String dataHash;

    @Column(name = "updated_by")
    private String updatedBy;

    @Column(name = "updated_at")
    private Instant updatedAt;
}
