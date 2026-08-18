package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.Objects;
import java.util.UUID;

/**
 * Composition child of AttendanceSheet - carries no identity of its own and
 * only exists inside its parent. The student is referenced by id so the entry
 * can be embedded without a full entity association.
 */
@Embeddable
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@EqualsAndHashCode
public class AttendanceEntry {

    @Column(name = "student_id", nullable = false)
    private UUID studentId;

    @Column(nullable = false)
    private String status;

    public AttendanceEntry withStatus(String newStatus) {
        return new AttendanceEntry(this.studentId, newStatus);
    }

    public boolean belongsTo(UUID id) {
        return Objects.equals(this.studentId, id);
    }
}