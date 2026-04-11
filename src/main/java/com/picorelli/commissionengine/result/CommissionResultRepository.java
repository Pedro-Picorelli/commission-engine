package com.picorelli.commissionengine.result;

import org.springframework.data.jpa.repository.JpaRepository;
import com.picorelli.commissionengine.commission.result.entity.CommissionResultEntity;

import java.util.List;
import java.util.UUID;

public interface CommissionResultRepository extends JpaRepository<CommissionResultEntity, UUID> {

    List<CommissionResultEntity> findAllByCompanyIdAndCycleIdAndDeletedAtIsNullOrderByUserIdAscCreatedAtAsc(
            UUID companyId,
            UUID cycleId
    );

    void deleteByCompanyIdAndCycleId(UUID companyId, UUID cycleId);
}
