package com.picorelli.commissionengine.user;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface UserRepository extends JpaRepository<UserEntity, UUID> {

    Optional<UserEntity> findByCompanyIdAndAuthUserId(UUID companyId, UUID authUserId);

    Optional<UserEntity> findByCompanyIdAndId(UUID companyId, UUID id);

    //List<UserEntity> findAllByCompanyId(UUID companyId);

    boolean existsByCompanyIdAndEmail(UUID companyId, String email);
    //findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc
    List<UserEntity> findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(UUID companyId);
}
