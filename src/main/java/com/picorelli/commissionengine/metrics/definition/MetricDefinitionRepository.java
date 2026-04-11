package com.picorelli.commissionengine.metrics.definition;

import com.picorelli.commissionengine.metrics.definition.entity.MetricDefinitionEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface MetricDefinitionRepository extends JpaRepository<MetricDefinitionEntity, UUID> {

    List<MetricDefinitionEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByCodeAsc(UUID companyId);

    Optional<MetricDefinitionEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);

    Optional<MetricDefinitionEntity> findByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(UUID companyId, String code);

    boolean existsByCompanyIdAndCodeIgnoreCaseAndDeletedAtIsNull(UUID companyId, String code);

    boolean existsByCompanyIdAndCodeIgnoreCaseAndIdAndDeletedAtIsNull(UUID companyId, String code, UUID id);
}
