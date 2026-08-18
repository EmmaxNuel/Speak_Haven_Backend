package com.speakhaven.repository;

import com.speakhaven.entity.ClassLevel;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface ClassLevelRepository extends JpaRepository<ClassLevel, UUID> {

    Optional<ClassLevel> findByName(String name);
}