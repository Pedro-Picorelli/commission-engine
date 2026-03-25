-- V2__users.sql

create table if not exists public.users (
                                            id uuid primary key default gen_random_uuid(),
    company_id uuid not null,
    auth_user_id uuid not null,
    name varchar not null,
    email varchar not null,
    manager_id uuid null,
    position_id uuid null,
    active boolean not null default true,
    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_users_company
    foreign key (company_id) references public.companies(id),

    constraint fk_users_manager
    foreign key (manager_id) references public.users(id),

    constraint uq_users_auth_user_id unique (auth_user_id),
    constraint uq_users_company_email unique (company_id, email)
    );

create index if not exists idx_users_company_id on public.users(company_id);
create index if not exists idx_users_manager_id on public.users(manager_id);