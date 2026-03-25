-- V3__permissions_schema.sql

-- 1) Permission Groups (por empresa)
create table if not exists public.permission_groups (
                                                        id uuid primary key default gen_random_uuid(),
    company_id uuid not null,
    name varchar not null,
    description varchar null,
    active boolean not null default true,
    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_permission_groups_company
    foreign key (company_id) references public.companies(id),

    constraint uq_permission_groups_company_name
    unique (company_id, name)
    );

create index if not exists idx_permission_groups_company_id
    on public.permission_groups(company_id);


-- 2) Permissions (global do sistema)
create table if not exists public.permissions (
                                                  id uuid primary key default gen_random_uuid(),
    resource varchar not null,
    action varchar not null,
    description varchar null,
    created_at timestamp not null default now(),

    constraint uq_permissions_resource_action
    unique (resource, action)
    );

create index if not exists idx_permissions_resource
    on public.permissions(resource);


-- 3) Group -> Permissions (N:N)
create table if not exists public.permission_group_permissions (
                                                        id uuid primary key default gen_random_uuid(),
    permission_group_id uuid not null,
    permission_id uuid not null,
    created_at timestamp not null default now(),

    constraint fk_permission_group_permissions_group
    foreign key (permission_group_id)
    references public.permission_groups(id),

    constraint fk_permission_group_permissions_permission
    foreign key (permission_id)
    references public.permissions(id),

    constraint uq_permission_group_permissions_permission_group_permissions
    unique (permission_group_id, permission_id)
    );

create index if not exists idx_permission_group_permissions_group_id
    on public.permission_group_permissions(permission_group_id);

create index if not exists idx_permission_group_permissions_permission_id
    on public.permission_group_permissions(permission_id);


-- 4) User -> Groups (N:N)
create table if not exists public.user_permission_groups (
                                                             id uuid primary key default gen_random_uuid(),
    user_id uuid not null,
    permission_group_id uuid not null,
    created_at timestamp not null default now(),

    constraint fk_user_permission_groups_user
    foreign key (user_id) references public.users(id),

    constraint fk_user_permission_groups_group
    foreign key (permission_group_id)
    references public.permission_groups(id),

    constraint uq_user_permission_groups_user_group
    unique (user_id, permission_group_id)
    );

create index if not exists idx_user_permission_groups_user_id
    on public.user_permission_groups(user_id);

create index if not exists idx_user_permission_groups_group_id
    on public.user_permission_groups(permission_group_id);