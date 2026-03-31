-- V5__positions.sql

create table if not exists public.positions (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,

    name varchar not null,
    description text,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_positions_company
        foreign key (company_id)
        references public.companies(id)
);

-- Evita duplicidade de nome dentro da mesma empresa
create unique index if not exists uq_positions_company_name
    on public.positions(company_id, lower(name))
    where deleted_at is null;

-- Índices para performance
create index if not exists idx_positions_company_id
    on public.positions(company_id);

create index if not exists idx_positions_deleted_at
    on public.positions(deleted_at);