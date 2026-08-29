package com.speakhaven.repository;

import com.speakhaven.entity.Teacher;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface TeacherRepository extends JpaRepository<Teacher, UUID> {

    Optional<Teacher> findByIdAndIsActiveTrue(UUID id);

    Optional<Teacher> findByClassLevelAssignedId(UUID classLevelId);

    Optional<Teacher> findByTeacherId(String teacherId);

    long countByTeacherIdStartsWith(String prefix);
}