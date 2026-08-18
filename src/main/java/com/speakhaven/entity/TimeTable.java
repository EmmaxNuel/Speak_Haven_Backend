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

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * Weekly timetable for a class group. Entries are composition children,
 * cascade-managed with orphan removal.
 */
@Entity
@Table(name = "time_table",
        uniqueConstraints = @UniqueConstraint(columnNames = "class_level_id"))
@Getter
@Setter
@NoArgsConstructor
public class TimeTable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @ManyToOne
    @JoinColumn(name = "class_level_id", nullable = false)
    private ClassLevel classLevel;

    @ElementCollection(fetch = FetchType.EAGER)
    @CollectionTable(name = "timetable_entry", joinColumns = @JoinColumn(name = "time_table_id"))
    private List<TimetableEntry> entries = new ArrayList<>();

    public TimeTable(ClassLevel classLevel) {
        this.classLevel = classLevel;
    }

    public List<TimetableEntry> viewTimetable() {
        return new ArrayList<>(entries);
    }
}