package com.speakhaven.repository;

import com.speakhaven.entity.GradeSheet;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface GradeSheetRepository extends JpaRepository<GradeSheet, UUID> {

    List<GradeSheet> findByStudentId(UUID studentId);

    List<GradeSheet> findByStudentIdAndSemesterAndAcademicYear(UUID studentId, String semester, String academicYear);

    Optional<GradeSheet> findByStudentIdAndSubjectIdAndSemesterAndAcademicYear(UUID studentId, UUID subjectId, String semester, String academicYear);
}