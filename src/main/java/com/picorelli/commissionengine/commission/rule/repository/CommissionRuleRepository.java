package com.picorelli.commissionengine.commission.rule.repository;

import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface CommissionRuleRepository extends JpaRepository<CommissionRuleEntity, UUID> {

    List<CommissionRuleEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByPriorityAscIdAsc(UUID companyId);

    Optional<CommissionRuleEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);
}
