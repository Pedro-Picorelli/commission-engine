package com.picorelli.commissionengine.metrics.value.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;

public record UpdateUserMetricRequest(
        @NotBlank(message = "Metric code is required")
        String metricCode,

        BigDecimal numericValue,
        boolean booleanValue
) {
}
