package com.picorelli.commissionengine.permission.assignment.repository;

import com.picorelli.commissionengine.permission.assignment.entity.UserPermissionGroupEntity;
import com.picorelli.commissionengine.permission.assignment.entity.UserPermissionGroupId;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.UUID;

public interface UserPermissionGroupRepository extends JpaRepository<UserPermissionGroupEntity, UserPermissionGroupId> {
    @Modifying
    @Query("delete from UserPermissionGroupEntity upg where upg.id.userId = :userId ")
    void deleteAllByUserId(@Param("userId")UUID userId);
}
