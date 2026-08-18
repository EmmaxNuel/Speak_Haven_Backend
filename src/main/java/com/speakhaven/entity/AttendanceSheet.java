package com.speakhaven.entity;

import jakarta.persistence.CollectionTable;
import jakarta.persistence.Column;
import jakarta.persistence.ElementCollection;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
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

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Attendance for one class on one date. Entries are composition children:
 * they are cascade-managed with orphan removal and never exist alone.
 */
@Entity
@Table(name = "attendance_sheet",
        uniqueConstraints = @UniqueConstraint(columnNames = {"class_level_id", "date"}))
@Getter
@Setter
@NoArgsConstructor
public class AttendanceSheet {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "class_level_id", nullable = false)
    private ClassLevel classLevel;

    @Column(nullable = false)
    private LocalDate date;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "attendance_entry", joinColumns = @JoinColumn(name = "attendance_sheet_id"))
    private List<AttendanceEntry> entries = new ArrayList<>();

    /**
     * Records (or updates) the status of a single student on this sheet.
     */
    public void markAttendance(UUID studentId, String status) {
        entries.removeIf(entry -> entry.belongsTo(studentId));
        entries.add(new AttendanceEntry(studentId, status));
    }

    public List<AttendanceEntry> viewAttendance() {
        return new ArrayList<>(entries);
    }
}