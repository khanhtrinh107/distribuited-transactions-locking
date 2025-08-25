package com.saga.lock.repository;

import com.saga.lock.entity.ResourceVersion;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ResourceVersionRepository extends JpaRepository<ResourceVersion, UUID> {
    Optional<ResourceVersion> findByResourceTypeAndResourceId(String resourceType, String resourceId);
}
