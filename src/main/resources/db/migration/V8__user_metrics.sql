-- V8__user_metrics

create table if not exists public.user_metrics (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,
    user_id uuid not null,
    cycle_id uuid not null,
    metric_code varchar not null,

    numeric_value numeric null,
    boolean_value boolean null,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_user_metrics_company
        foreign key (company_id) references public.companies(id),

    constraint fk_user_metrics_user
        foreign key (user_id) references public.users(id),

    constraint fk_user_metrics_cycle
        foreign key (cycle_id) references public.commission_cycles(id)
);

--create unique index if not exists uq_user_metrics_company_cycle_user_metrics
--    on public.user_metrics(company_id, cycle_id, user_id, upper(metric_code))
--    where deleted_at is null;

create index if not exists idx_user_metrics_company_id
    on public.user_metrics(company_id);

create index if not exists idx_user_metrics_user_id
    on public.user_metrics(user_id);

create index if not exists idx_user_metrics_cycle_id
    on public.user_metrics(cycle_id);

create index if not exists idx_user_metrics_deleted_at
    on public.user_metrics(deleted_at);