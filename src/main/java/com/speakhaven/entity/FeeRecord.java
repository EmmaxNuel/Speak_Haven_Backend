package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.UUID;

/**
 * What a student owes for a given term. The balance is never stored; it is
 * always computed as amountDue minus the sum of confirmed payments for that
 * student and term.
 */
@Entity
@Table(name = "fee_record",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "term"}))
@Getter
@Setter
@NoArgsConstructor
public class FeeRecord {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private String term;

    @Column(nullable = false)
    private Float amountDue;

    public FeeRecord(Student student, String term, Float amountDue) {
        this.student = student;
        this.term = term;
        this.amountDue = amountDue;
    }
}