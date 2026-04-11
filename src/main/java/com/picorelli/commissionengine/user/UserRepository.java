package com.picorelli.commissionengine.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByCompanyIdAndAuthUserId(UUID companyId, UUID authUserId);

    Optional<UserEntity> findByCompanyIdAndIdAndDeletedAtIsNull(UUID companyId, UUID id);

    boolean existsByCompanyIdAndEmail(UUID companyId, String email);

    List<UserEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(UUID companyId);
}
