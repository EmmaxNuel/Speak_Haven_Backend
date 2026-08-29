package com.speakhaven.entity;

import jakarta.persistence.Column;
import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("ADMIN")
@Getter
@Setter
@NoArgsConstructor
public class Admin extends User {

    /** Human-friendly login id, e.g. "ADM0001". Never the UUID — purely a login/display convenience. */
    @Column(name = "admin_id", unique = true)
    private String adminId;

    @Override
    public Role getRole() {
        return Role.ADMIN;
    }
}