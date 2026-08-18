package com.speakhaven.entity;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.util.ArrayList;
import java.util.List;

@Entity
@DiscriminatorValue("PARENT")
@Getter
@Setter
@NoArgsConstructor
public class Parent extends User {

    @OneToMany(mappedBy = "parent")
    private List<Student> children = new ArrayList<>();

    @Override
    public Role getRole() {
        return Role.PARENT;
    }
}