package com.picorelli.commissionengine.permission.group.dto;

import java.util.UUID;

public record PermissionGroupResponse(
        UUID id,
        UUID companyId,
        String name,
        String description
) {
}
