package com.picorelli.commissionengine.commission.rule;

import com.picorelli.commissionengine.commission.rule.dto.CreatCommissionRuleRequest;
import com.picorelli.commissionengine.commission.rule.dto.UpdateCommissionRuleRequest;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleApplyType;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleEntity;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleType;
import com.picorelli.commissionengine.commission.rule.repository.CommissionRuleRepository;
import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.metrics.definition.MetricDefinitionRepository;
import com.picorelli.commissionengine.positions.PositionRepository;
import com.picorelli.commissionengine.user.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
public class CommissionRuleService {

    private final CommissionRuleRepository repo;
    private final UserRepository userRepo;
    private final PositionRepository positionRepo;
    private final MetricDefinitionRepository metricDefinitionRepo;

    public CommissionRuleService (
            CommissionRuleRepository repo,
            UserRepository userRepo,
            PositionRepository positionRepo,
            MetricDefinitionRepository metricDefinitionRepo
    ) {
        this.repo = repo;
        this.userRepo = userRepo;
        this.positionRepo = positionRepo;
        this.metricDefinitionRepo = metricDefinitionRepo;
    }

    public List<CommissionRuleEntity> listCurrentCompanyRules() {
        UUID companyId = TenantContext.getCompanyId();
        return repo.findAllByCompanyIdAndDeletedAtIsNullOrderByPriorityAscIdAsc(companyId);
    }

    public CommissionRuleEntity create(CreatCommissionRuleRequest request) {
        UUID companyId = TenantContext.getCompanyId();

        CommissionRuleEntity entity = new CommissionRuleEntity();
        entity.setCompanyId(companyId);

        applyRequest(entity, companyId, request.appliesToType(), request.userId(), request.positionId(),
                request.ruleType(), request.baseMetricCode(), request.targetMetricCode(),
                request.percentage(), request.fixedAmount(), request.targetValue(),
                request.minValue(), request.maxValue(), request.bonusPercentage(),
                request.validFrom(), request.validTo(), request.priority(), request.active());

        return repo.save(entity);
    }

    public CommissionRuleEntity update(UUID id, UpdateCommissionRuleRequest request) {
        UUID companyId = TenantContext.getCompanyId();

        CommissionRuleEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Commission rule not found"));

        applyRequest(entity, companyId, request.appliesToType(), request.userId(), request.positionId(),
                request.ruleType(), request.baseMetricCode(), request.targetMetricCode(),
                request.percentage(), request.fixedAmount(), request.targetValue(),
                request.minValue(), request.maxValue(), request.bonusPercentage(),
                request.validFrom(), request.validTo(), request.priority(), request.active());

        return repo.save(entity);
    }

    public void delete(UUID id) {
        UUID companyId = TenantContext.getCompanyId();

        CommissionRuleEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Commission rule not found"));

        entity.setDeletedAt(Instant.now());
        repo.save(entity);
    }

    private void applyRequest(
            CommissionRuleEntity entity,
            UUID companyId,
            String appliesToTypeRaw,
            UUID userId,
            UUID positionId,
            String ruleTypeRaw,
            String baseMetricCode,
            String targetMetricCode,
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
        CommissionRuleApplyType appliesToType = parseApplyType(appliesToTypeRaw);
        CommissionRuleType ruleType = parseRuleType(ruleTypeRaw);

        validateTarget(companyId, appliesToType, userId, positionId);
        validateMetricCode(companyId, baseMetricCode, false);
        validateMetricCode(companyId, targetMetricCode, true);
        validateRuleFields(ruleType, percentage, fixedAmount, bonusPercentage);

        entity.setAppliesToType(appliesToType);
        entity.setUserId(userId);
        entity.setPositionId(positionId);
        entity.setRuleType(ruleType);

        entity.setBaseMetricCode(normalizeNullable(baseMetricCode));
        entity.setTargetMetricCode(normalizeNullable(targetMetricCode));

        entity.setPercentage(percentage);
        entity.setFixedAmount(fixedAmount);
        entity.setTargetValue(targetValue);
        entity.setMinValue(minValue);
        entity.setMaxValue(maxValue);
        entity.setBonusPercentage(bonusPercentage);

        entity.setValidFrom(validFrom);
        entity.setValidTo(validTo);
        entity.setPriority(priority != null ? priority : 0);
        entity.setActive(active != null ? active : true);
    }

    private CommissionRuleApplyType parseApplyType(String raw) {
        try {
            return CommissionRuleApplyType.valueOf(raw.trim().toUpperCase());
        } catch (Exception e) {
            throw new ForbiddenException("Invalid appliesTotype. Allowed value: USER, POSITION");
        }
    }
    private CommissionRuleType parseRuleType(String raw) {
        try {
            return CommissionRuleType.valueOf(raw.trim().toUpperCase());
        }catch (Exception e) {
            throw new ForbiddenException("""
                    Invalid ruleType. Allowed values:
                    PERCENTAGE_OVER_METRIC,
                    FIXED_AMOUNT_IF_TARGET_REACHED,
                    BONUS_PERCENTAGE_IF_TARGET_REACHED
                    """.replace("\n", " ").trim());
        }
    }

    private void validateTarget(UUID companyId,CommissionRuleApplyType appliesType, UUID userId, UUID positionId) {
        if(appliesType == CommissionRuleApplyType.USER) {
            if(userId == null) {
                throw new ForbiddenException(("userId is required when appliesToType is USER"));
            }

            userRepo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, userId)
                    .orElseThrow(() -> new NotFoundException("User not found"));
            return;
        }

        if(positionId == null) {
            throw new ForbiddenException("positionId is required when appliesToType is POSITION");
        }

        positionRepo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, positionId)
                .orElseThrow(() -> new NotFoundException("Position not found"));
    }

    private void validateMetricCode(UUID companyId, String metricCode, boolean optional) {
        if (metricCode == null || metricCode.isBlank()) {
            if (optional) {
                return;
            }
            throw new ForbiddenException("baseMetricCode is required");
        }

        metricDefinitionRepo.findByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(companyId, metricCode)
                .orElseThrow(() -> new NotFoundException("Metric definition not found: " + metricCode));
    }

    private void validateRuleFields(
            CommissionRuleType ruleType,
            BigDecimal percentage,
            BigDecimal fixedAmount,
            BigDecimal bonusPercentage
    ) {
        switch (ruleType) {
            case PERCENTAGE_OVER_METRIC -> {
                if (percentage == null) {
                    throw new ForbiddenException("percentage is required for PERCENTAGE_OVER_METRIC");
                }
            }
            case FIXED_AMOUNT_IF_TARGET_REACHED -> {
                if (fixedAmount == null) {
                    throw new ForbiddenException("percentage is required for FIXED_AMOUNT_IF_TARGET_REACHED");
                }
            }
            case BONUS_PERCENTAGE_IF_TARGET_REACHED -> {
                if (bonusPercentage == null) {
                    throw new ForbiddenException("percentage is required for BONUS_PERCENTAGE_IF_TARGET_REACHED");
                }
            }
        }
    }

    private String normalizeNullable(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim().toUpperCase();
    }
}
