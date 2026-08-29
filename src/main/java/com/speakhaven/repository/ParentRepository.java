package com.speakhaven.repository;

import com.speakhaven.entity.Parent;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ParentRepository extends JpaRepository<Parent, UUID> {

    Optional<Parent> findByIdAndIsActiveTrue(UUID id);

    Optional<Parent> findByParentId(String parentId);

    long countByParentIdStartsWith(String prefix);
}