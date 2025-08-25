package com.saga.lock.repository;

import com.saga.lock.entity.ResourceSnapshot;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ResourceSnapshotRepository extends JpaRepository<ResourceSnapshot, UUID> {
    List<ResourceSnapshot> findByResourceTypeAndResourceId(String resourceType, String resourceId);
}
