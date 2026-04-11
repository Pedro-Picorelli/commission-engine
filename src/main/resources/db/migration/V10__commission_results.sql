--V10__commission_results.sql

create table if not exists public.commission_results (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,
    user_id uuid not null,
    cycle_id uuid not null,

    base_value numeric null,
    calculated_value numeric not null,
    rule_id uuid null,
    rule_snapshot jsonb null,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_commission_results_company
        foreign key (company_id)
        references public.companies(id),

    constraint fk_commission_results_user
        foreign key (user_id)
        references public.users,

    constraint fk_commission_results_cycle
        foreign key (cycle_id)
        references public.commission_cycles(id),

    constraint fk_commission_results_rule
        foreign key (rule_id)
        references public.commission_rules(id)
);

create index if not exists idx_commission_results_company_id
    on public.commission_results(company_id);

create index if not exists idx_commission_results_user_id
    on public.commission_results(user_id);

create index if not exists idx_commission_results_cycle_id
    on public.commission_results(cycle_id);

create index if not exists idx_commission_results_rule_id
    on public.commission_results(rule_id);

create index if not exists idx_commission_results_deleted_at
    on public.commission_results(deleted_at);