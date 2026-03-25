package com.picorelli.commissionengine.permission.group.controller;

import com.picorelli.commissionengine.permission.group.dto.PermissionGroupListItemResponse;
import com.picorelli.commissionengine.permission.group.entity.PermissionGroupEntity;
import com.picorelli.commissionengine.permission.group.service.PermissionGroupService;
import com.picorelli.commissionengine.permission.assignment.dto.UpdatePermissionGroupPermissionsRequest;
import com.picorelli.commissionengine.permission.group.dto.CreatePermissionGroupRequest;
import com.picorelli.commissionengine.permission.group.dto.PermissionGroupResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/permission-groups")
public class PermissionGroupController {

    private final PermissionGroupService service;

    public PermissionGroupController(PermissionGroupService service){
        this.service = service;
    }

    @PreAuthorize("hasAuthority('PERMISSION_GROUPS.EDIT')")
    @PostMapping
    public PermissionGroupResponse create(@Valid @RequestBody CreatePermissionGroupRequest request) {
        PermissionGroupEntity entity = service.create(request);

        return new PermissionGroupResponse(
                entity.getId(),
                entity.getCompanyId(),
                entity.getName(),
                entity.getDescription()
        );
    }

    @PreAuthorize("hasAuthority('PERMISSION_GROUPS.EDIT')")
    @PostMapping("/{id}/permissions")
    public void replacePermission(
            @PathVariable("id") UUID id,
            @Valid @RequestBody UpdatePermissionGroupPermissionsRequest request
    ) {
        service.replacePermissions(id, request.permission());
    }

    @PreAuthorize(("hasAuthority('PERMISSION_GROUPS.VIEW')"))
    @GetMapping()
    public List<PermissionGroupListItemResponse> list() {
        return service.listCurrentCompanyGroups()
                .stream()
                .map(group -> new PermissionGroupListItemResponse(
                        group.getId(),
                        group.getName(),
                        group.getDescription()
                ))
                .toList();
    }
}
