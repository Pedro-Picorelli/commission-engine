package com.picorelli.commissionengine.metrics.value;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserMetricRepository extends JpaRepository<UserMetricEntity, UUID> {

    List<UserMetricEntity> findAllByCompanyIdAndCycleIdAndDeletedAtIsNullOrderByMetricCodeAsc(
            UUID companyId,
            UUID cycleId
    );

    List<UserMetricEntity> findAllByCompanyIdAndCycleIdAndUserIdAndDeletedAtIsNullOrderByMetricCodeAsc(
            UUID companyId,
            UUID cycleId,
            UUID userId
    );

    Optional<UserMetricEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);

    Optional<UserMetricEntity> findByCompanyIdAndMetricCodeIgnoreCaseAndDeletedAtIsNull(UUID companyId, String metricCode);

    boolean existsByCompanyIdAndCycleIdAndUserIdAndMetricCodeIgnoreCaseAndDeletedAtIsNull(
            UUID companyId,
            UUID cycleId,
            UUID userId,
            String metricCode
    );

    boolean existsByCompanyIdAndCycleIdAndUserIdAndMetricCodeIgnoreCaseAndIdNotAndDeletedAtIsNull(
            UUID companyId,
            UUID cycleId,
            UUID userId,
            String metricCode,
            UUID id
    );
}
