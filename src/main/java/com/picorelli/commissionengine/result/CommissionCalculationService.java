package com.picorelli.commissionengine.result;

import com.picorelli.commissionengine.commission.result.entity.CommissionResultEntity;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleApplyType;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleEntity;
import com.picorelli.commissionengine.commission.rule.repository.CommissionRuleRepository;
import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.cycle.CommissionCycleRepository;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleEntity;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleStatus;
import com.picorelli.commissionengine.metrics.value.UserMetricEntity;
import com.picorelli.commissionengine.metrics.value.UserMetricRepository;
import com.picorelli.commissionengine.user.UserEntity;
import com.picorelli.commissionengine.user.UserRepository;
import jakarta.transaction.Transactional;
import org.springframework.stereotype.Service;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

@Service
public class CommissionCalculationService {

    private final CommissionCycleRepository commissionCycleRepository;
    private final CommissionRuleRepository commissionRuleRepository;
    private final UserMetricRepository userMetricRepository;
    private final CommissionResultRepository commissionResultRepository;
    private final UserRepository userRepository;
    private final ObjectMapper objectMapper;

    public CommissionCalculationService(
            CommissionCycleRepository commissionCycleRepository,
            CommissionRuleRepository commissionRuleRepository,
            UserMetricRepository userMetricRepository,
            CommissionResultRepository commissionResultRepository,
            UserRepository userRepository,
            ObjectMapper objectMapper
    ) {
        this.commissionCycleRepository = commissionCycleRepository;
        this.commissionRuleRepository = commissionRuleRepository;
        this.userMetricRepository = userMetricRepository;
        this.commissionResultRepository = commissionResultRepository;
        this.userRepository = userRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public void calculate(UUID cycleId) {
        UUID companyId = TenantContext.getCompanyId();

        CommissionCycleEntity cycle = commissionCycleRepository
                .findByCompanyIdAndIdAndDeletedAtIsNull(companyId, cycleId)
                .orElseThrow(() -> new NotFoundException("Commission cycle not found"));

        if (cycle.getStatus() == CommissionCycleStatus.CLOSED) {
            throw new ForbiddenException("Closed commission cycles cannot be recalculated");
        }

        List<UserEntity> users = userRepository.findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(companyId);
        List<CommissionRuleEntity> rules = commissionRuleRepository.findAllByCompanyIdAndDeletedAtIsNullOrderByPriorityAscIdAsc(companyId);

        for (UserEntity user : users) {
            List<UserMetricEntity> metrics = userMetricRepository
                    .findAllByCompanyIdAndCycleIdAndUserIdAndDeletedAtIsNullOrderByMetricCodeAsc(companyId, cycleId, user.getId());

            Map<String, UserMetricEntity> metricsByCode = new HashMap<>();
            for (UserMetricEntity metric : metrics) {
                metricsByCode.put(metric.getMetricCode().toUpperCase(), metric);
            }

            List<CommissionRuleEntity> applicableRules = rules.stream()
                    .filter(rule -> isRuleApplicableToUser(rule, user))
                    .filter(rule -> rule.getActive() != null && rule.getActive())
                    .toList();

            for (CommissionRuleEntity rule : applicableRules) {
                CalculationOutcome outcome = calculateRule(rule, metricsByCode);

                if (outcome == null) {
                    continue;
                }

                CommissionResultEntity result = new CommissionResultEntity();
                result.setCompanyId(companyId);
                result.setUserId(user.getId());
                result.setCycleId(cycleId);
                result.setRuleId(rule.getId());
                result.setBaseValue(outcome.baseValue());
                result.setCalculatedValue(outcome.calculatedValue());
                result.setRuleSnapshot(toJsonSnapshot(rule));

                commissionResultRepository.save(result);
            }
        }
    }

    public List<CommissionResultEntity> list(UUID cycle) {
        UUID companyId =TenantContext.getCompanyId();
        return commissionResultRepository.findAllByCompanyIdAndCycleIdAndDeletedAtIsNullOrderByUserIdAscCreatedAtAsc(companyId, cycle);
    }

    private boolean isRuleApplicableToUser(CommissionRuleEntity rule, UserEntity user) {
        if (rule.getAppliesToType() == CommissionRuleApplyType.USER) {
            return Objects.equals(rule.getUserId(), user.getId());
        }

        if (rule.getAppliesToType() == CommissionRuleApplyType.POSITION) {
            return Objects.equals(rule.getPositionId(), user.getPositionId());
        }

        return false;
    }

    private CalculationOutcome calculateRule(CommissionRuleEntity rule, Map<String, UserMetricEntity> metricsByCode) {
        return switch (rule.getRuleType()) {
            case PERCENTAGE_OVER_METRIC -> calculatePercentageOverMetric(rule, metricsByCode);
            case FIXED_AMOUNT_IF_TARGET_REACHED -> calculateFixedAmountIfTargetReached(rule,metricsByCode);
            case BONUS_PERCENTAGE_IF_TARGET_REACHED -> calculateBonusPercentageIfTargetReached(rule, metricsByCode);
        };
    }

    private CalculationOutcome calculatePercentageOverMetric(
            CommissionRuleEntity rule,
            Map<String, UserMetricEntity> metricsByCode
    ) {
        UserMetricEntity baseMetric = getNumericMetric(metricsByCode, rule.getBaseMetricCode());
        if (baseMetric == null || rule.getPercentage() == null) {
            return null;
        }

        BigDecimal baseValue = baseMetric.getNumericValue();
        BigDecimal calculatedValue = percentageOf(baseValue, rule.getPercentage());

        return new CalculationOutcome(baseValue, calculatedValue);
    }

    private CalculationOutcome calculateFixedAmountIfTargetReached(
            CommissionRuleEntity rule,
            Map<String, UserMetricEntity> metricsByCode
    ) {
        UserMetricEntity targetMetric = getNumericMetric(metricsByCode, rule.getTargetMetricCode());
        if(targetMetric == null || rule.getFixedAmount() == null || rule.getTargetValue() == null) {
            return null;
        }

        if (targetMetric.getNumericValue().compareTo(rule.getTargetValue()) < 0) {
            return null;
        }
        return new CalculationOutcome(targetMetric.getNumericValue(), rule.getTargetValue());
    }

    private CalculationOutcome calculateBonusPercentageIfTargetReached(
            CommissionRuleEntity rule,
            Map<String, UserMetricEntity> metricsByCode
    ) {
        UserMetricEntity baseMetric = getNumericMetric(metricsByCode, rule.getBaseMetricCode());
        if (baseMetric == null || rule.getBonusPercentage() == null) {
            return null;
        }

        boolean targetReached = false;

        if (rule.getTargetMetricCode() != null) {
            UserMetricEntity targetMetric = metricsByCode.get(rule.getTargetMetricCode().toUpperCase());

            if (targetMetric != null) {
                if (targetMetric.getNumericValue() != null && rule.getTargetValue() != null) {
                    targetReached = targetMetric.getNumericValue().compareTo(rule.getTargetValue()) >= 0;
                } else if (targetMetric.getBooleanValue() != null) {
                    targetReached = Boolean.TRUE.equals(targetMetric.getBooleanValue());
                }
            }
        }

        if (!targetReached) {
            return null;
        }

        BigDecimal baseValue = baseMetric.getNumericValue();
        BigDecimal calculatedValue = percentageOf(baseValue, rule.getBonusPercentage());

        return new CalculationOutcome(baseValue, calculatedValue);
    }

    private UserMetricEntity getNumericMetric(Map<String, UserMetricEntity> metricsByCode, String metricCode) {
        if (metricCode == null || metricCode.isBlank()) {
            return null;
        }

        UserMetricEntity metric = metricsByCode.get(metricCode.toUpperCase());
        if (metric == null || metric.getNumericValue() == null) {
            return null;
        }

        return metric;
    }

    private BigDecimal percentageOf(BigDecimal base, BigDecimal percentage) {
        return base
                .multiply(percentage)
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
    }

    private String toJsonSnapshot(CommissionRuleEntity rule) {
        try {
            Map<String, Object> data = new HashMap<>();
            data.put("id", rule.getId());
            data.put("appliesToType", rule.getAppliesToType());
            data.put("userId", rule.getUserId());
            data.put("positionId", rule.getPositionId());
            data.put("ruleType", rule.getRuleType());
            data.put("baseMetricCode", rule.getBaseMetricCode());
            data.put("targetMetricCode", rule.getTargetMetricCode());
            data.put("percentage", rule.getPercentage());
            data.put("fixedAmount", rule.getFixedAmount());
            data.put("targetValue", rule.getTargetValue());
            data.put("minValue", rule.getMinValue());
            data.put("maxValue", rule.getMaxValue());
            data.put("bonusPercentage", rule.getBonusPercentage());
            data.put("priority", rule.getPriority());
            data.put("active", rule.getActive());

            return objectMapper.writeValueAsString(data);
        } catch (Exception ex) {
            return "{}";
        }
    }

    private record CalculationOutcome(BigDecimal baseValue, BigDecimal calculatedValue) {}
}
