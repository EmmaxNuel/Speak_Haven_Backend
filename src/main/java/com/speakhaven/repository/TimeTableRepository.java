package com.speakhaven.repository;

import com.speakhaven.entity.TimeTable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TimeTableRepository extends JpaRepository<TimeTable, UUID> {

    Optional<TimeTable> findByClassLevelId(UUID classLevelId);
}