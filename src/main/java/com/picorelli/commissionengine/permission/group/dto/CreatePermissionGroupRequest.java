package com.picorelli.commissionengine.permission.group.dto;

import jakarta.validation.constraints.NotBlank;

public record CreatePermissionGroupRequest(
        @NotBlank(message = "Name is required")
        String name,

        String description
) {
}
