package com.speakhaven.repository;

import com.speakhaven.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface StudentRepository extends JpaRepository<Student, UUID> {

    Optional<Student> findByIdAndIsActiveTrue(UUID id);

    Optional<Student> findByRegistrationNumber(String registrationNumber);

    long countByRegistrationNumberStartsWith(String prefix);

    List<Student> findAllByIsActiveTrue();

    List<Student> findByParentId(UUID parentId);

    List<Student> findByParentIdAndIsActiveTrue(UUID parentId);

    List<Student> findByClassLevelId(UUID classLevelId);

    List<Student> findByClassLevelIdAndIsActiveTrue(UUID classLevelId);

    boolean existsByIdAndParentId(UUID id, UUID parentId);
}