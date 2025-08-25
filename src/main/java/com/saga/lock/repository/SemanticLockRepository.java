package com.saga.lock.repository;

import com.saga.lock.entity.SemanticLock;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SemanticLockRepository extends JpaRepository<SemanticLock, UUID> {
    Optional<SemanticLock> findByResourceTypeAndResourceId(String resourceType, String resourceId);
    void deleteByResourceTypeAndResourceId(String resourceType, String resourceId);
}
