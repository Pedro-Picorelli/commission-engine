package com.picorelli.commissionengine.user;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.common.tenant.TenantContext;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.UUID;
import java.util.logging.Logger;

@Service
public class UserService {

    private final UserRepository repo;

    public UserService(UserRepository repo) {
        this.repo = repo;
    }

    public UserEntity requireCurrentUser(Jwt jwt) {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }

        UUID authUserId = UUID.fromString(jwt.getSubject());

        return repo.findByCompanyIdAndAuthUserId(companyId, authUserId)
                .orElseThrow(() -> new ForbiddenException(
                        "Authenticated user is not registered in this company"
                ));
    }

    public List<UserEntity> listCurrentCompanyUsers() {
        UUID companyId = TenantContext.getCompanyId();
        if (companyId == null) {
            throw new IllegalStateException("TenantContext companyId is null (TenantFilter not applied?)");
        }
        return repo.findAllByCompanyIdAndDeletedAtIsNullOrderByNameAsc(companyId);
    }

}