package com.picorelli.commissionengine.positions;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.errors.NotFoundException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.positions.dto.CreatePositionRequest;
import com.picorelli.commissionengine.positions.dto.UpdatePositionRequest;
import org.hibernate.annotations.NotFound;
import org.springframework.stereotype.Service;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

@Service
public class PositionService {

    private final PositionRepository repo;

    public PositionService(PositionRepository repo) {
        this.repo = repo;
    }

    public List<PositionEntity> listCurrentCompanyPositions() {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }
        return repo.findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(companyId);
    }

    public PositionEntity create(CreatePositionRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }

        if(repo.existsByCompanyIdAndNameAndDeletedAtIsNull(companyId, request.name())) {
            throw new IllegalStateException("A position with name already exists in this company");
        }

        PositionEntity entity = new PositionEntity();
        entity.setCompanyId(companyId);
        entity.setName(request.name());
        entity.setDescription(request.description());

        return repo.save(entity);
    }

    public PositionEntity update(UUID id, UpdatePositionRequest request) {
        UUID companyId = TenantContext.getCompanyId();
        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }

        PositionEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException("Position not found"));

        if (repo.existsByCompanyIdAndNameAndIdNotAndDeletedAtIsNull(companyId, request.name(), id)) {
            throw new ForbiddenException(("A position with this name already exists in this company"));
        }

        entity.setName(request.name());
        entity.setDescription(request.description());

        return repo.save(entity);
    }

    public void delete(UUID id) {
        UUID companyId = TenantContext.getCompanyId();
        if(companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null");
        }
        PositionEntity entity = repo.findByCompanyIdAndIdAndDeletedAtIsNull(companyId, id)
                .orElseThrow(() -> new NotFoundException(("Position not found")));

        entity.setDeletedAt(Instant.now());
        repo.save(entity);
    }
}
