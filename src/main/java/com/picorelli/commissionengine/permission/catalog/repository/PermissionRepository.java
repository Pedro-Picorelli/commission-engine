package com.picorelli.commissionengine.permission.catalog.repository;

import com.picorelli.commissionengine.permission.catalog.dto.PermissionItem;
import com.picorelli.commissionengine.permission.catalog.entity.PermissionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionRepository extends JpaRepository<PermissionEntity, UUID> {
    Optional<PermissionEntity> findByResource(String resource);

    Optional<PermissionEntity> findByResourceAndAction(String resource, String action);
}
