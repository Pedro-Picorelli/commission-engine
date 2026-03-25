package com.picorelli.commissionengine.user.dto;

import java.util.List;
import java.util.UUID;

public record UserPermissionsResponse(
        UUID userId,
        UUID companyId,
        List<String> permissions
) {
}
