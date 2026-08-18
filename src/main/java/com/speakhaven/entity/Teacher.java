package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

/**
 * Teacher owns the bidirectional Teacher <-> ClassLevel association. ClassLevel
 * maps back with mappedBy so there is a single foreign key column.
 */
@Entity
@DiscriminatorValue("TEACHER")
@Getter
@Setter
@NoArgsConstructor
public class Teacher extends User {

    @Column
    private String teacherName;

    @OneToOne
    @JoinColumn(name = "class_level_id")
    private ClassLevel classLevelAssigned;

    @Override
    public Role getRole() {
        return Role.TEACHER;
    }
}