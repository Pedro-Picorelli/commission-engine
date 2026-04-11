package com.picorelli.commissionengine.metrics.value;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.cycle.CommissionCycleRepository;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleEntity;
import com.picorelli.commissionengine.metrics.definition.MetricDefinitionRepository;
import com.picorelli.commissionengine.metrics.definition.entity.MetricDefinitionEntity;
import com.picorelli.commissionengine.metrics.definition.entity.MetricType;
import com.picorelli.commissionengine.metrics.value.dto.CreateUserMetricRequest;
import com.picorelli.commissionengine.metrics.value.dto.UpdateUserMetricRequest;
import com.picorelli.commissionengine.user.UserEntity;
import com.picorelli.commissionengine.user.UserRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class UserMetricService {

    private final UserMetricRepository repo;
    private final UserRepository userRepo;
    private final CommissionCycleRepository commissionCycleRepo;
    private final MetricDefinitionRepository metricDefinitionRepo;

    public UserMetricService(
            UserMetricRepository repo,
            UserRepository userRepo,
            CommissionCycleRepository commissionCycleRepo,
            MetricDefinitionRepository metricDefinitionRepo
    ) {
        this.repo = repo;
        this.userRepo = userRepo;
        this.commissionCycleRepo = commissionCycleRepo;
        this.metricDefinitionRepo = metricDefinitionRepo;
    }

    public List<UserMetricEntity> list(UUID cycleId, UUID userId) {
        UUID companyId = TenantContext.getCompanyId();

        if (userId != null) {
            return  repo.findAllByCompanyIdAndCycleIdAndUserIdAndDeletedAtIsNullOrderByMetricCodeAsc(
                    companyId,
                    cycleId,
                    userId
            );
        }

        return repo.findAllByCompanyIdAndCycleIdAndDeletedAtIsNullOrderByMetricCodeAsc(
                companyId,
                cycleId
        );
    }

    public UserMetricEntity create(CreateUserMetricRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        String normalizedMetricCode = normalizeCode(request.metricCode());

        validateUser(companyId, request.userId());
        validateCycle(companyId, request.cycleId());

        MetricDefinitionEntity metricDefinition = metricDefinitionRepo
                .findByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(companyId, normalizedMetricCode)
                .orElseThrow(() -> new NotFoundException("Metric definition not found"));

        validateMetricValue(metricDefinition.getType(), request.numericValue(), request.booleanValue());

        if (repo.existsByCompanyIdAndCycleIdAndUserIdAndMetricCodeIgnoreCaseAndDeletedAtIsNull(
                companyId,
                request.cycleId(),
                request.userId(),
                normalizedMetricCode
        )) {
            throw new ForbiddenException("A value for this metric already exists for this user in this cycle");
        }

        UserMetricEntity entity = new UserMetricEntity();
        entity.setCompanyId(companyId);
        entity.setUserId(request.userId());
        entity.setCycleId(request.cycleId());
        entity.setMetricCode(normalizedMetricCode);
        entity.setNumericValue(request.numericValue());
        entity.setBooleanValue(request.booleanValue());

        return repo.save(entity);
    }

    public UserMetricEntity update(UUID id, UpdateUserMetricRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        String normalizeMetricCode = normalizeCode(request.metricCode());

        UserMetricEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("User metric not found"));

        MetricDefinitionEntity metricDefinition = metricDefinitionRepo
                .findByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(companyId, normalizeMetricCode)
                .orElseThrow(() -> new NotFoundException("Metric definition not found"));

        validateMetricValue(metricDefinition.getType(), request.numericValue(), request.booleanValue());

        if (repo.existsByCompanyIdAndCycleIdAndUserIdAndMetricCodeIgnoreCaseAndIdNotAndDeletedAtIsNull(
                companyId,
                entity.getCycleId(),
                entity.getUserId(),
                normalizeMetricCode,
                id
        )) {
            throw new ForbiddenException("A value for this metric already exists for this user in this cycle");
        }

        entity.setMetricCode(normalizeMetricCode);
        entity.setNumericValue(request.numericValue());
        entity.setBooleanValue(request.booleanValue());

        return repo.save(entity);
    }

    public void deleted(UUID id) {
        UUID companyId = TenantContext.getCompanyId();

        UserMetricEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("User metric npt found"));

        entity.setDeletedAt(Instant.now());

        repo.save(entity);
    }

    private void validateUser(UUID companyId, UUID userId) {
        UserEntity user = userRepo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, userId)
                .orElseThrow(() -> new NotFoundException("User not found"));
    }

    private void validateCycle(UUID companyId, UUID cycleId) {
        CommissionCycleEntity cycle = commissionCycleRepo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, cycleId)
                .orElseThrow(() ->  new NotFoundException("Commission cycle not found"));
    }

    private void validateMetricValue(MetricType type, BigDecimal numericValue, Boolean booleanValue) {
        if (type == MetricType.NUMERIC) {
            if (numericValue == null) {
                throw new ForbiddenException("numericValue is required for NUMERIC metrics");
            }
            if (booleanValue != null) {
                throw new ForbiddenException("booleanValue must be null for NUMERIC metrics");
            }
            return;
        }
        if (type == MetricType.BOOLEAN) {
            if (booleanValue == null) {
                throw new ForbiddenException("booleanValue is required for BOOLEAN metrics");
            }
            if (numericValue != null) {
                throw new ForbiddenException("numericValue must be null for BOOLEAN metrics");
            }
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }
}
