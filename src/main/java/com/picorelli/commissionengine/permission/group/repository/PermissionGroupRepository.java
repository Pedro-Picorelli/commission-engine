package com.picorelli.commissionengine.permission.group.repository;

import com.picorelli.commissionengine.permission.group.dto.PermissionGroupListItemResponse;
import com.picorelli.commissionengine.permission.group.entity.PermissionGroupEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PermissionGroupRepository extends JpaRepository<PermissionGroupEntity, UUID> {

    Optional<PermissionGroupEntity> findByCompanyIdAndId(UUID companyId, UUID id);

    boolean existsByCompanyIdAndName(UUID companyId, String name);

    List<PermissionGroupEntity> findByCompanyIdAndIdIn(UUID CompanyId, List<UUID> ids);

    List<PermissionGroupEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(UUID CompanyId);
}
