package com.picorelli.commissionengine.cycle;

import com.picorelli.commissionengine.cycle.entity.CommissionCycleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommissionCycleRepository extends JpaRepository<CommissionCycleEntity, UUID> {

    List<CommissionCycleEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByYearDescMonthDesc(UUID companyId);

    Optional<CommissionCycleEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);

    boolean existsByCompanyIdAndYearAndMonthAndDeletedAtIsNull(UUID companyId, Integer year, Integer month);

    boolean existsByCompanyIdAndYearAndMonthAndIdAndDeletedAtIsNull(
            UUID companyId,
            Integer year,
            Integer month,
            UUID id
    );
}
