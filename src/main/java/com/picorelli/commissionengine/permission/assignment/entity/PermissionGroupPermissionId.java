package com.picorelli.commissionengine.permission.assignment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class    PermissionGroupPermissionId implements Serializable {

    @Column(name = "permission_group_id")
    private UUID permissionGroupId;

    @Column(name = "permission_id")
    private UUID permissionId;

    public PermissionGroupPermissionId() {
    }

    public PermissionGroupPermissionId(UUID permissionGroupId, UUID permissionId) {
        this.permissionGroupId = permissionGroupId;
        this.permissionId = permissionId;
    }

    public UUID getPermissionGroupId() {
        return permissionGroupId;
    }

    public void setPermissionGroupId(UUID permissionGroupId) {
        this.permissionGroupId = permissionGroupId;
    }

    public UUID getPermissionId() {
        return permissionId;
    }

    public void setPermissionId(UUID permissionId) {
        this.permissionId = permissionId;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof PermissionGroupPermissionId that)) return false;
        return Objects.equals(permissionGroupId, that.permissionGroupId)
                && Objects.equals(permissionId, that.permissionId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(permissionGroupId, permissionId);
    }
}
