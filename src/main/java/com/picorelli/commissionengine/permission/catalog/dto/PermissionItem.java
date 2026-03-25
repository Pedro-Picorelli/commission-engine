package com.picorelli.commissionengine.permission.catalog.dto;

import jakarta.validation.constraints.NotBlank;

public record PermissionItem(
        @NotBlank(message = "Resource is required")
        String resource,

        @NotBlank(message = "Action is required")
        String action
) {
}
