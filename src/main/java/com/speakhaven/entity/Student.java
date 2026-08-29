package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.time.LocalDate;

@Entity
@DiscriminatorValue("STUDENT")
@Getter
@Setter
@NoArgsConstructor
public class Student extends User {

    @Column(name = "registration_number", unique = true)
    private String registrationNumber;

    @Column
    private String studentName;

    private LocalDate dateOfBirth;

    private LocalDate enrollmentDate;

    @ManyToOne
    @JoinColumn(name = "class_level_id")
    private ClassLevel classLevel;

    @ManyToOne
    @JoinColumn(name = "parent_id")
    private Parent parent;

    @Override
    public Role getRole() {
        return Role.STUDENT;
    }
}