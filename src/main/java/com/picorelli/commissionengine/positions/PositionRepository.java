package com.picorelli.commissionengine.positions;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface PositionRepository extends JpaRepository<PositionEntity, UUID> {

    List<PositionEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(UUID companyId);

    Optional<PositionEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);

    boolean existsByCompanyIdAndNameAndDeletedAtIsNull(UUID companyId, String name);

    boolean existsByCompanyIdAndNameAndIdNotAndDeletedAtIsNull(UUID companyId, String name, UUID id);
}
