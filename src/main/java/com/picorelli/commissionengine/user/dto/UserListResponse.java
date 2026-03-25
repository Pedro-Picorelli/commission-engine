package com.picorelli.commissionengine.user.dto;

import java.util.UUID;

public record UserListResponse(
        UUID id,
        UUID authUserId,
        String name,
        String email,
        boolean active
) {
}
