-- V6__cycles.sql

create table if not exists public.commission_cycles (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,
    year integer not null,
    month integer not null,
    status varchar(10) not null,
    closed_at timestamp null,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_commission_cycles_company
    foreign key (company_id) references public.companies(id),

    constraint chk_commission_cycles_month
        check (month between 1 and 12),

    constraint chk_commission_cycles_status
        check (status in ('OPEN', 'CLOSED'))

);
create unique index if not exists uq_commission_cycles_company_year_month
    on public.commission_cycles(company_id, year, month)
    where deleted_at is null;

create index if not exists idx_commission_cycles_company_id
    on public.commission_cycles(company_id);

create index if not exists idx_commission_cycles_deleted_at
    on public.commission_cycles(deleted_at);

create index if not exists idx_commission_cycles_status
    on public.commission_cycles(status);