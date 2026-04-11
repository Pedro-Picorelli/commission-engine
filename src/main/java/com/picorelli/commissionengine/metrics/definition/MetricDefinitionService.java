package com.picorelli.commissionengine.metrics.definition;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.metrics.definition.dto.CreateMetricDefinitionRequest;
import com.picorelli.commissionengine.metrics.definition.dto.UpdateMetricDefinitionRequest;
import com.picorelli.commissionengine.metrics.definition.entity.MetricDefinitionEntity;
import com.picorelli.commissionengine.metrics.definition.entity.MetricType;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class MetricDefinitionService {

    private final MetricDefinitionRepository repo;

    public MetricDefinitionService(MetricDefinitionRepository repo) {
        this.repo = repo;
    }

    public List<MetricDefinitionEntity> listCurrentCompanyMetrics() {
        UUID companyId = TenantContext.getCompanyId();
        return repo.findAllByCompanyIdAndDeletedAtIsNullOrderByCodeAsc(companyId);
    }

    public MetricDefinitionEntity create(CreateMetricDefinitionRequest request) {
        UUID companyId = TenantContext.getCompanyId();

        String normalizeCode = normalizeCode(request.code());

        if(repo.existsByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(companyId, normalizeCode)) {
            throw new ForbiddenException("A metric with code already exists in this company");
        }

        MetricDefinitionEntity entity = new MetricDefinitionEntity();
        entity.setCompanyId(companyId);
        entity.setCode(request.code());
        entity.setType(parseType(request.type()));
        entity.setDescription(request.description());

        return repo.save(entity);
    }

    public MetricDefinitionEntity update(UUID id, UpdateMetricDefinitionRequest request) {
        UUID companyId = TenantContext.getCompanyId();

        MetricDefinitionEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Metric definition not found"));

        String normalizeCode = normalizeCode(request.code());

        if(repo.existsByCompanyIdAndCodeIgnoreCaseAndIdAndDeletedAtIsNull(companyId, normalizeCode, id)) {
            throw new ForbiddenException("A metric with this code already exists in this company");
        }

        entity.setCode(request.code());
        entity.setType(parseType(request.type()));
        entity.setDescription(request.description());

        return repo.save(entity);
    }

    public void delete(UUID id) {
        UUID companyId = TenantContext.getCompanyId();

        MetricDefinitionEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Metric definition not found"));

        entity.setDeletedAt(Instant.now());
        repo.save(entity);
    }

    private MetricType parseType(String rawType) {
        try {
            return MetricType.valueOf(rawType.trim().toUpperCase());
        }catch (Exception ex) {
            throw new ForbiddenException("Invalid metric type. Allowed values: NUMERIC, BOOLEAN");
        }
    }

    private String normalizeCode(String code) {
        return code.trim().toUpperCase();
    }
}
