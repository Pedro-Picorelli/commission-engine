package com.picorelli.commissionengine.metrics.value.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record UserMetricResponse(
        UUID id,
        UUID userId,
        UUID cycleId,
        String metricCode,
        BigDecimal numericValue,
        Boolean booleanValue
) {
}
