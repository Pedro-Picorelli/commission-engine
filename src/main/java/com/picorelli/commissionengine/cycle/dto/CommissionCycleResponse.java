package com.picorelli.commissionengine.cycle.dto;

import java.time.Instant;
import java.util.UUID;

public record CommissionCycleResponse(
        UUID id,
        Integer year,
        Integer month,
        String status,
        Instant closedAt
) {
}
