package com.picorelli.commissionengine.permission.group.service;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.permission.assignment.entity.PermissionGroupPermissionId;
import com.picorelli.commissionengine.permission.assignment.entity.PermissionGroupPermissionsEntity;
import com.picorelli.commissionengine.permission.assignment.repository.PermissionGroupPermissionsRespository;
import com.picorelli.commissionengine.permission.catalog.dto.PermissionItem;
import com.picorelli.commissionengine.permission.catalog.entity.PermissionEntity;
import com.picorelli.commissionengine.permission.catalog.repository.PermissionRepository;
import com.picorelli.commissionengine.permission.group.dto.CreatePermissionGroupRequest;
import com.picorelli.commissionengine.permission.group.dto.PermissionGroupListItemResponse;
import com.picorelli.commissionengine.permission.group.entity.PermissionGroupEntity;
import com.picorelli.commissionengine.permission.group.repository.PermissionGroupRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PermissionGroupService {

    private final PermissionGroupRepository repository;
    private final PermissionRepository permissionRepository;
    private final PermissionGroupPermissionsRespository permissionGroupPermissionsRespository;

    public PermissionGroupService(
            PermissionGroupRepository repository,
            PermissionRepository permissionRepository,
            PermissionGroupPermissionsRespository permissionGroupPermissionsRespository
    ) {
        this.repository = repository;
        this.permissionRepository = permissionRepository;
        this.permissionGroupPermissionsRespository = permissionGroupPermissionsRespository;
    }

    public PermissionGroupEntity create(CreatePermissionGroupRequest request) {
        UUID companyId = TenantContext.getCompanyId();

        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }

        if(repository.existsByCompanyIdAndName(companyId, request.name())) {
            throw new ForbiddenException("A permission group with this name already exists in this company");
        }

        PermissionGroupEntity entity = new PermissionGroupEntity();
        entity.setCompanyId(companyId);
        entity.setName(request.name());
        entity.setDescription(request.description());

        return repository.save(entity);
    }

    @Transactional
    public void replacePermissions(UUID groupId, List<PermissionItem> requestPermissions) {
        UUID companyId = TenantContext.getCompanyId();

        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }

        PermissionGroupEntity group = repository.findByCompanyIdAndId(companyId, groupId)
                .orElseThrow(() -> new ForbiddenException("Permission group not found in this company"));

        permissionGroupPermissionsRespository.deleteByIdPermissionGroupId(group.getId());

        for(PermissionItem item : requestPermissions) {
            PermissionEntity permission = permissionRepository
                    .findByResourceAndAction(item.resource(), item.action())
                    .orElseThrow(() -> new ForbiddenException("Permission group not found in this company"));
            PermissionGroupPermissionsEntity entity = new PermissionGroupPermissionsEntity();
            entity.setId(new PermissionGroupPermissionId(group.getId(), permission.getId()));

            permissionGroupPermissionsRespository.save(entity);
        }
    }

    public List<PermissionGroupEntity> listCurrentCompanyGroups() {
        UUID companyId = TenantContext.getCompanyId();
        if(companyId == null) {
            throw new IllegalStateException(("TenantContext companyId is null"));
        }
        return repository.findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(companyId);
    }
}
