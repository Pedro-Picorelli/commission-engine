package com.picorelli.commissionengine.permission.group.dto;

import java.util.UUID;

public record PermissionGroupListItemResponse(
        UUID id,
        String name,
        String descrition
) {
}
