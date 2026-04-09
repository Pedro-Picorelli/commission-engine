package com.picorelli.commissionengine.commission.rule.dto;

import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleApplyType;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleType;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record CommissionRuleResponse(
        UUID id,
        CommissionRuleApplyType appliesToType,
        UUID userId,
        UUID positionId,
        CommissionRuleType ruleType,
        String baseMetricCode,
        String targetMetricCode,
        BigDecimal percentage,
        BigDecimal fixedAmount,
        BigDecimal targetValue,
        BigDecimal minValue,
        BigDecimal maxValue,
        LocalDate validFrom,
        LocalDate validTo,
        Integer priority,
        Boolean active
) {
}
