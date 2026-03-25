package com.picorelli.commissionengine.permission.assignment.repository;

import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.UUID;
@Repository
public class UserPermissionQueryRepository {

    private final JdbcTemplate jdbc;

    public UserPermissionQueryRepository(JdbcTemplate jdbc){
        this.jdbc = jdbc;
    }

    public List<String> findPermissionCodesByUserId(UUID userId) {
        String sql = """
            select distinct p.resource
            from user_permission_groups upg
            join permission_groups pg on pg.id = upg.permission_group_id
            join permission_group_permissions pgp on pgp.permission_group_id = pg.id
            join permissions p on p.id = pgp.permission_id
            where upg.user_id = ?
              and pg.deleted_at is null
        """;

        return jdbc.queryForList(sql, String.class, userId);
    }

    public  List<String> findPermissionKeysByUserId(UUID userId) {
        String sql = """
                select distinct p.resource || '.' || p.action as permission_key
                from user_permission_groups upg
                join permission_groups pg on pg.id = upg.permission_group_id
                join permission_group_permissions pgp on pgp.permission_group_id = pg.id
                join permissions p on p.id = pgp.permission_id
                where upg.user_id = ?
                  and pg.deleted_at is null
                order by permission_key
                """;

        return jdbc.queryForList(sql, String.class, userId);
    }
}
