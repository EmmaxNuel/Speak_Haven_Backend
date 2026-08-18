package com.speakhaven.repository;

import com.speakhaven.entity.FeeRecord;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface FeeRecordRepository extends JpaRepository<FeeRecord, UUID> {

    List<FeeRecord> findByStudentId(UUID studentId);

    Optional<FeeRecord> findByStudentIdAndTerm(UUID studentId, String term);
}