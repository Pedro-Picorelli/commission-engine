package com.picorelli.commissionengine.user.dto;

import java.util.UUID;

public record UserMeResponse(
        UUID id,
        UUID companyId,
        UUID authUserId,
        String name,
        String email
) {}
