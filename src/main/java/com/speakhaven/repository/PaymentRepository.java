package com.speakhaven.repository;

import com.speakhaven.entity.Payment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.UUID;

public interface PaymentRepository extends JpaRepository<Payment, UUID> {

    List<Payment> findByStudentId(UUID studentId);

    List<Payment> findByStudentIdOrderByDateDesc(UUID studentId);

    @Query("select coalesce(sum(p.amount), 0) from Payment p where p.student.id = :studentId and p.term = :term")
    Float sumAmountByStudentIdAndTerm(@Param("studentId") UUID studentId, @Param("term") String term);

    boolean existsByProviderReference(String providerReference);
}