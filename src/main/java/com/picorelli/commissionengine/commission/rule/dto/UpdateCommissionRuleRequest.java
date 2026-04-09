package com.picorelli.commissionengine.commission.rule.dto;

import jakarta.validation.constraints.NotBlank;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateCommissionRuleRequest(

        @NotBlank(message = "appliesToType is required")
        String appliesToType,

        UUID userId,
        UUID positionId,

        String baseMetricCode,
        String targetMetricCode,

        @NotBlank(message = "ruleType is required")
        String ruleType,

        BigDecimal percentage,
        BigDecimal fixedAmount,
        BigDecimal targetValue,
        BigDecimal minValue,
        BigDecimal maxValue,
        BigDecimal bonusPercentage,

        LocalDate validFrom,
        LocalDate validTo,

        Integer priority,
        Boolean active
) {
}
