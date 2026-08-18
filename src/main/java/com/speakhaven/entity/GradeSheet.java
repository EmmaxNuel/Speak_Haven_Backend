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
 * One student's result for one subject in one semester. Grading is always the
 * fixed test + exam model (testMax + examMax = 100).
 */
@Entity
@Table(name = "grade_sheet",
        uniqueConstraints = @UniqueConstraint(columnNames = {"student_id", "subject_id", "semester", "academicYear"}))
@Getter
@Setter
@NoArgsConstructor
public class GradeSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "student_id", nullable = false)
    private Student student;

    @ManyToOne
    @JoinColumn(name = "subject_id", nullable = false)
    private Subject subject;

    private Float testScore = 0f;

    private Float examScore = 0f;

    @Column(nullable = false)
    private Float testMax = 40f;

    @Column(nullable = false)
    private Float examMax = 60f;

    @Column(nullable = false)
    private String semester;

    @Column(nullable = false)
    private String academicYear;

    @Column(length = 2000)
    private String teacherComment;

    @Column(length = 2000)
    private String principalComment;

    public Float calculateTotal() {
        float test = testScore == null ? 0f : testScore;
        float exam = examScore == null ? 0f : examScore;
        return test + exam;
    }
}