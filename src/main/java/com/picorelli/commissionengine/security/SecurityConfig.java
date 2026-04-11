package com.picorelli.commissionengine.security;

import com.picorelli.commissionengine.common.errors.ForbiddenException;
import com.picorelli.commissionengine.permission.assignment.repository.UserPermissionQueryRepository;
import com.picorelli.commissionengine.user.UserEntity;
import com.picorelli.commissionengine.user.UserRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.convert.converter.Converter;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import org.springframework.security.config.annotation.method.configuration.EnableMethodSecurity;
import org.springframework.security.config.annotation.web.builders.HttpSecurity;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.server.resource.authentication.JwtAuthenticationToken;
import org.springframework.security.web.SecurityFilterChain;

import java.util.List;
import java.util.UUID;

@Configuration
@EnableMethodSecurity
public class SecurityConfig {

    @Bean
    SecurityFilterChain securityFilterChain(
            HttpSecurity http,
            Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthConverter
    ) throws Exception {

        http.csrf(csrf -> csrf.disable());

        http.authorizeHttpRequests(auth -> auth
                        .requestMatchers(
                                "/health",
                                "/v3/api-docs/",
                                "/v3/api-docs/**",
                                "/swagger-ui/**",
                                "/swagger-ui.html",
                                "/swagger-resources/**",
                                "/webjars/**"
                        ).permitAll()
                        .anyRequest().authenticated()
        );

        http.oauth2ResourceServer(oauth2 -> oauth2
                .jwt(jwt -> jwt.jwtAuthenticationConverter(jwtAuthConverter))
        );

        return http.build();
    }

    @Bean
    Converter<Jwt, ? extends AbstractAuthenticationToken> jwtAuthConverter(
            UserRepository userRepository,
            UserPermissionQueryRepository permissionQueryRepository
    ) {
        return jwt -> {
            UUID authUserId = UUID.fromString(jwt.getSubject());

            String companyIdStr = jwt.getClaimAsString("company_id");
            if(companyIdStr == null || companyIdStr.isBlank()){
                throw new ForbiddenException("Missing company_id claim");
            }


            UUID companyId = UUID.fromString(companyIdStr);

            UserEntity user = userRepository.findByCompanyIdAndAuthUserId(companyId, authUserId)
                    .orElseThrow(() -> new ForbiddenException(
                            "Authenticated user is not registered in this company"
                    ));

            List<String> codes = permissionQueryRepository
                    .findPermissionKeysByUserId(user.getId());

            var authorities = codes.stream()
                    .map(SimpleGrantedAuthority::new)
                    .toList();

            return new JwtAuthenticationToken(jwt, authorities);
        };
    }
}