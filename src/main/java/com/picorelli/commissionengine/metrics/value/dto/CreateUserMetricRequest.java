package com.picorelli.commissionengine.metrics.value.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;
import java.util.UUID;

public record CreateUserMetricRequest(
        @NotNull(message = "User id is required")
        UUID userId,

        @NotNull(message = "Cycle id is required")
        UUID cycleId,

        @NotBlank(message = "Metric code is required")
        String metricCode,

        BigDecimal numericValue,
        boolean booleanValue
) {
}
