package com.picorelli.commissionengine.permission.assignment.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name = "user_permission_groups")
public class UserPermissionGroupEntity {

    @EmbeddedId
    private UserPermissionGroupId id;

    @Column(name = "created_at")
    private Instant createdAt;

    public UserPermissionGroupId getId() {
        return id;
    }

    public void setId(UserPermissionGroupId id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    @PrePersist
    void onCreat(){
        this.createdAt = Instant.now();
    }
}
