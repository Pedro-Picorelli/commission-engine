package com.picorelli.commissionengine.permission.assignment.repository;

import com.picorelli.commissionengine.permission.assignment.entity.PermissionGroupPermissionId;
import com.picorelli.commissionengine.permission.assignment.entity.PermissionGroupPermissionsEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface PermissionGroupPermissionsRespository  extends JpaRepository<PermissionGroupPermissionsEntity, PermissionGroupPermissionId> {
    void deleteByIdPermissionGroupId(UUID permissionGroupId);
}
