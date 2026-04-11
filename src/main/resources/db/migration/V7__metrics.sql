-- V7__metrics.sql

create table if not exists public.metrics_definitions (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,
    code varchar not null,
    type varchar not null,
    description text null,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_metrics_definitions_company
        foreign key (company_id) references public.companies(id)
);

create unique index if not exists uq_metrics_definitions_company_code
    on public.metrics_definitions(company_id, upper(code))
    where deleted_at is nulL;

create index if not exists idx_metrics_definitions_company_id
    on public.metrics_definitions(company_id);

create index if not exists idx_metrics_definitions_deleted_at
    on public.metrics_definitions(deleted_at);

--create table if not exists public.user_metrics(
--    id uuid primary key default gen_random_uuid(),
--
--    company_id uuid not null,
--    user_id uuid not null,
--    cycle_id uuid not null,
--    metric_code varchar(250) not null,
--    numeric_value integer,
--    boolean_value boolean,
--
--    created_at timestamp not null default now(),
--    updated_at timestamp not null default now(),
--    deleted_at timestamp null,
--
--    constraint fk_user_metrics_company
--        foreign key (company_id) references public.companies(id),
--
--    constraint fk_user_metrics_user
--        foreign key (user_id) references public.users(id),
--);