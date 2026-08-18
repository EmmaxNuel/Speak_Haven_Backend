package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDateTime;
import java.util.UUID;

/**
 * Tracks an online payment that was initiated but not yet confirmed, so a
 * parent closing the browser mid-payment does not leave the system in a broken
 * state. A Payment row is only created once a provider webhook verifies success.
 */
@Entity
@Table(name = "payment_attempt")
@Getter
@Setter
@NoArgsConstructor
public class PaymentAttempt {

    public enum Status {
        PENDING,
        SUCCESSFUL,
        FAILED
    }

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @Column(nullable = false)
    private Float amount;

    @Column(nullable = false)
    private String term;

    @Column(nullable = false)
    private String provider;

    @Column(nullable = false, unique = true)
    private String reference;

    @Column(name = "email")
    private String email;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Status status = Status.PENDING;

    @Column(nullable = false)
    private LocalDateTime createdAt = LocalDateTime.now();

    private LocalDateTime updatedAt;
}