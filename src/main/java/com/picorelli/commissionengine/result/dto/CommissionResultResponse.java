package com.picorelli.commissionengine.result.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record CommissionResultResponse(
        UUID id,
        UUID userId,
        UUID cycleId,
        BigDecimal baseValue,
        BigDecimal calculatedValue,
        UUID ruleId,
        String ruleSnapshot
) {
}
