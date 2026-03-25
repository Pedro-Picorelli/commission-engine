package com.picorelli.commissionengine.security;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.permission.assignment.repository.UserPermissionQueryRepository;
import com.picorelli.commissionengine.user.UserEntity;
import com.picorelli.commissionengine.user.UserRepository;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.UUID;

@Component
public class CustomJwtAuthenticationConverter implements Converter<Jwt, AbstractAuthenticationToken> {

    private final UserRepository userRepository;
    private final UserPermissionQueryRepository userPermissionQueryRepository;

    public CustomJwtAuthenticationConverter(
            UserRepository userRepository,
            UserPermissionQueryRepository userPermissionQueryRepository
    ) {
        this.userRepository = userRepository;
        this.userPermissionQueryRepository = userPermissionQueryRepository;
    }

    @Override
    public AbstractAuthenticationToken convert(Jwt jwt) {
        String companyIdRaw = jwt.getClaimAsString("company_id");

        if (companyIdRaw == null || companyIdRaw.isBlank()) {
            throw new ForbiddenException(("Missing company_id claim"));
        }

        UUID companyId = UUID.fromString(companyIdRaw);
        UUID authUserId = UUID.fromString(jwt.getSubject());

        UserEntity user = userRepository.findByCompanyIdAndAuthUserId(companyId, authUserId)
                .orElseThrow(() -> new ForbiddenException(
                        "Authenticated user is not registered is this company"
                ));
        List<SimpleGrantedAuthority> authorities = userPermissionQueryRepository
                .findPermissionKeysByUserId(user.getId())
                .stream()
                .map(SimpleGrantedAuthority::new)
                .toList();
        return new JwtAuthenticationToken(jwt, authorities);
    }
}
