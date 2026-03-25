package com.picorelli.commissionengine.permission.assignment.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

@Embeddable
public class UserPermissionGroupId implements Serializable {

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "permission_group_id")
    private UUID permissionGroupId;

    public UserPermissionGroupId() {}

    public UserPermissionGroupId(UUID userId, UUID permissionGroupId){
        this.userId = userId;
        this.permissionGroupId = permissionGroupId;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getPermissionGroupId() {
        return permissionGroupId;
    }

    public void setPermissionGroupId(UUID permissionGroupId) {
        this.permissionGroupId = permissionGroupId;
    }

    @Override
    public boolean equals(Object o){
        if (this == o) return true;
        if(!(o instanceof UserPermissionGroupId that)) return false;
        return Objects.equals(userId, that.userId)
                && Objects.equals(permissionGroupId, that.permissionGroupId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId, permissionGroupId);
    }
}
