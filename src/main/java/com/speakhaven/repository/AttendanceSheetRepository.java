package com.speakhaven.repository;

import com.speakhaven.entity.AttendanceSheet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface AttendanceSheetRepository extends JpaRepository<AttendanceSheet, UUID> {

    Optional<AttendanceSheet> findByClassLevelIdAndDate(UUID classLevelId, LocalDate date);

    List<AttendanceSheet> findByClassLevelIdOrderByDateDesc(UUID classLevelId);

    List<AttendanceSheet> findAllByOrderByDateDesc();
}