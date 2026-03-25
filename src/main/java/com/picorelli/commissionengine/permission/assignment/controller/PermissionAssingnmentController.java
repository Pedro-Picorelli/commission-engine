package com.picorelli.commissionengine.permission.assignment.controller;

import com.picorelli.commissionengine.permission.assignment.dto.UpdateUserPermissionGroupRequest;
import com.picorelli.commissionengine.permission.assignment.service.PermissionAssingnmentService;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/users")
public class PermissionAssingnmentController {
    private final PermissionAssingnmentService service;

    public PermissionAssingnmentController(PermissionAssingnmentService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('PERMISSION_GROUPS.EDIT')")
    @PostMapping("/{id}/permission-groups")
    public void replaceUserPermissionGroups(
            @PathVariable("id")UUID id,
            @Valid @RequestBody UpdateUserPermissionGroupRequest request
    ) {
       service.replaceUserPermissionGroups(id, request.permissionGroupIds());
    }
}
