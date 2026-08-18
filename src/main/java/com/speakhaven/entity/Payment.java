package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;
import java.util.UUID;

/**
 * A confirmed payment. Payments can be recorded manually by an Admin, or
 * created automatically when an online payment provider confirms success. In
 * the latter case recordedBy is null and {@code provider} identifies the
 * channel.
 */
@Entity
@Getter
@Setter
@NoArgsConstructor
public class Payment {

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
    private LocalDate date;

    @Column(nullable = false)
    private String term;

    @ManyToOne
    @JoinColumn(name = "recorded_by")
    private Admin recordedBy;

    @Column(name = "provider", nullable = false)
    private String provider;

    @Column(name = "provider_reference")
    private String providerReference;
}