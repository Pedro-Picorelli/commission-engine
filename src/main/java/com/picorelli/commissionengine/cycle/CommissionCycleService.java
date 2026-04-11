package com.picorelli.commissionengine.cycle;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.cycle.dto.CreateCommissionCycleRequest;
import com.picorelli.commissionengine.cycle.dto.UpdateCommissionCycleRequest;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleEntity;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleStatus;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class CommissionCycleService {

    private final CommissionCycleRepository repo;

    public CommissionCycleService(CommissionCycleRepository repo) {
        this.repo = repo;
    }

    public List<CommissionCycleEntity> listCurrentCompanyCycles() {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }
        return repo.findAllByCompanyIdAndDeletedAtIsNullOrderByYearDescMonthDesc(companyId);
    }

    public CommissionCycleEntity create(CreateCommissionCycleRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }

        if(repo.existsByCompanyIdAndYearAndMonthAndDeletedAtIsNull(
                companyId,
                request.year(),
                request.month()
        )) {
            throw new ForbiddenException("A commission cycle already exists for this year and month");
        }

        CommissionCycleEntity entity = new CommissionCycleEntity();
        entity.setCompanyId(companyId);
        entity.setYear(request.year());
        entity.setMonth(request.month());
        entity.setStatus(CommissionCycleStatus.OPEN);

        return repo.save(entity);
    }

    public CommissionCycleEntity update(UUID id, UpdateCommissionCycleRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }

        CommissionCycleEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Commission cycle not found"));

        if(entity.getStatus() == CommissionCycleStatus.CLOSED) {
            throw new ForbiddenException("Closed commission cycles cannot be edited");
        }

        if(repo.existsByCompanyIdAndYearAndMonthAndIdAndDeletedAtIsNull(
                companyId,
                request.year(),
                request.month(),
                id
        )) {
            throw new ForbiddenException("A commission cycle already exists for this year and month");
        }

        entity.setYear(request.year());
        entity.setMonth(request.month());

        return repo.save(entity);
    }

    public CommissionCycleEntity close(UUID id) {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }

        CommissionCycleEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Commission cycle not found"));

        if (entity.getStatus() == CommissionCycleStatus.CLOSED) {
            throw new ForbiddenException("Commission cycle is already closed");
        }

        entity.setStatus(CommissionCycleStatus.CLOSED);
        entity.setClosedAt(Instant.now());

        return repo.save(entity);
    }
}
