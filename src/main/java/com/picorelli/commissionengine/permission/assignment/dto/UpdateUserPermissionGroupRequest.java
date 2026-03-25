package com.picorelli.commissionengine.permission.assignment.dto;

import jakarta.validation.constraints.NotEmpty;

import java.util.List;
import java.util.UUID;

public record UpdateUserPermissionGroupRequest(
        @NotEmpty(message = "Permission group ids cannot be empty")
        List<UUID> permissionGroupIds
) {
}
