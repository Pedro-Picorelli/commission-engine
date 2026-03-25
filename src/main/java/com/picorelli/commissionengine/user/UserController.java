package com.picorelli.commissionengine.user;

import com.picorelli.commissionengine.common.tenant.TenantContext;
import com.picorelli.commissionengine.permission.assignment.repository.UserPermissionGroupRepository;
import com.picorelli.commissionengine.permission.assignment.repository.UserPermissionQueryRepository;
import com.picorelli.commissionengine.user.dto.UserListResponse;
import com.picorelli.commissionengine.user.dto.UserMeResponse;
import com.picorelli.commissionengine.user.dto.UserPermissionsResponse;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
public class UserController {

    private final UserService service;
    private final UserRepository repo;
    private final UserPermissionQueryRepository userPermissionQueryRepository;

    public UserController(UserService service, UserRepository repo, UserPermissionQueryRepository userPermissionQueryRepository) {
        this.service = service;
        this.repo = repo;
        this.userPermissionQueryRepository = userPermissionQueryRepository;
    }
    @PreAuthorize("hasAuthority('USERS.VIEW')")
    @GetMapping()
    public List<UserListResponse> list() {
        return service.listCurrentCompanyUsers()
                .stream()
                .map(user -> new UserListResponse(
                        user.getId(),
                        user.getAuthUserId(),
                        user.getName(),
                        user.getEmail(),
                        user.isActive()
                ))
                .toList();
    }

    @PreAuthorize("hasAuthority('USERS.VIEW')")
    @GetMapping("/me")
    public UserMeResponse me(@AuthenticationPrincipal Jwt jwt) {
        var user = service.requireCurrentUser(jwt);

        return new UserMeResponse(
                user.getId(),
                user.getCompanyId(),
                user.getAuthUserId(),
                user.getName(),
                user.getEmail()
        );
    }

    //@PreAuthorize("hasAuthority('USERS.VIEW')")
    //@GetMapping
    //public List<UserEntity> list() {
    //    return repo.findAllByCompanyId(TenantContext.getCompanyId());
    //}

    @PreAuthorize("hasAuthority('USERS.VIEW')")
    @GetMapping("/me/permissions")
    public UserPermissionsResponse myPermissions(@AuthenticationPrincipal Jwt jwt) {
        var user = service.requireCurrentUser(jwt);

        return new UserPermissionsResponse(
                user.getId(),
                user.getCompanyId(),
                userPermissionQueryRepository.findPermissionKeysByUserId(user.getId())
        );
    }

    @PreAuthorize("hasAuthority('USERS.VIEW')")
    @GetMapping("/me/authorities")
    public Object authorities(Authentication authentication) {
        return authentication.getAuthorities();
    }
}
