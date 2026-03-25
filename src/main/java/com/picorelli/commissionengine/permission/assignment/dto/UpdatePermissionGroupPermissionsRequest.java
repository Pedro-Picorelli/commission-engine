package com.picorelli.commissionengine.permission.assignment.dto;

import com.picorelli.commissionengine.permission.catalog.dto.PermissionItem;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record UpdatePermissionGroupPermissionsRequest(
        @NotEmpty(message = "Permission codes cannot be empty")
        List<@Valid PermissionItem> permission
) {
}
