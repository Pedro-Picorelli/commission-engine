package com.picorelli.commissionengine.permission.assignment.service;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.permission.assignment.entity.UserPermissionGroupEntity;
import com.picorelli.commissionengine.permission.assignment.entity.UserPermissionGroupId;
import com.picorelli.commissionengine.permission.assignment.repository.UserPermissionGroupRepository;
import com.picorelli.commissionengine.permission.group.entity.PermissionGroupEntity;
import com.picorelli.commissionengine.permission.group.repository.PermissionGroupRepository;
import com.picorelli.commissionengine.user.UserEntity;
import com.picorelli.commissionengine.user.UserRepository;
import jakarta.transaction.Transactional;
import org.flywaydb.core.internal.license.FlywayRedgateEditionRequiredException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;

@Service
public class PermissionAssingnmentService {

    private final UserRepository userRepository;
    private final PermissionGroupRepository permissionGroupRepository;
    private final UserPermissionGroupRepository userPermissionGroupRepository;

    public PermissionAssingnmentService(
            UserRepository userRepository,
            PermissionGroupRepository permissionGroupRepository,
            UserPermissionGroupRepository userPermissionGroupRepository
    ) {
        this.userRepository = userRepository;
        this.permissionGroupRepository = permissionGroupRepository;
        this.userPermissionGroupRepository = userPermissionGroupRepository;
    }

    @Transactional
    public void replaceUserPermissionGroups(UUID userId, List<UUID> permissionGroupIds){
        UUID companyId = TenantContext.getCompanyId();

        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }

        UserEntity user = userRepository.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, userId)
                .orElseThrow(() -> new ForbiddenException("User not found in this company"));

        List<PermissionGroupEntity> groups = permissionGroupRepository.findByCompanyIdAndIdIn(companyId, permissionGroupIds);

        if(groups.size() != permissionGroupIds.size()) {
            throw new FlywayRedgateEditionRequiredException("One or more permission groups are invalid for this company");
        }

        userPermissionGroupRepository.deleteAllByUserId(user.getId());

        for ( PermissionGroupEntity group : groups) {
            UserPermissionGroupEntity entity = new UserPermissionGroupEntity();
            entity.setId(new UserPermissionGroupId(user.getId(), group.getId()));

            userPermissionGroupRepository.save(entity);
        }

    }
}