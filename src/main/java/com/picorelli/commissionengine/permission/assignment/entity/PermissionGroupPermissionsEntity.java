package com.picorelli.commissionengine.permission.assignment.entity;

import jakarta.persistence.*;

import java.time.Instant;

@Entity
@Table(name ="permission_group_permissions")
public class PermissionGroupPermissionsEntity {
    @EmbeddedId
    private PermissionGroupPermissionId id;

    @Column(name = "created_at")
    private Instant createdAt;

    @PrePersist
    void onCreat(){
        this.createdAt = Instant.now();
    }

    public PermissionGroupPermissionId getId() {
        return id;
    }

    public void setId(PermissionGroupPermissionId id) {
        this.id = id;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }
}
