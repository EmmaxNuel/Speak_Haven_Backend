package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.OneToMany;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

/**
 * A full class group such as "JSS2A" (grade + section combined). Holds the
 * reverse side of the Teacher association and the roster of enrolled students.
 */
@Entity
@Table(name = "class_level")
@Getter
@Setter
@NoArgsConstructor
public class ClassLevel {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    @Column(updatable = false, nullable = false)
    private UUID id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToOne(mappedBy = "classLevelAssigned")
    private Teacher teacherAssigned;

    @OneToMany(mappedBy = "classLevel")
    private List<Student> students = new ArrayList<>();

    public ClassLevel(String name) {
        this.name = name;
    }
}