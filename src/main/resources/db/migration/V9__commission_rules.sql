--V9__commission_rules.sql

create table if not exists public.commission_rules (
    id uuid primary key default gen_random_uuid(),

    company_id uuid not null,

    applies_to_type varchar not null,
    user_id uuid null,
    position_id uuid null,

    rule_type varchar not null,

    base_metric_code varchar null,
    target_metric_code varchar null,

    percentage numeric null,
    fixed_amount numeric null,
    target_value numeric null,
    min_value numeric null,
    max_value numeric null,
    bonus_percentage numeric null,

    valid_from date null,
    valid_to date null,

    priority integer not null default 0,
    active boolean not null default true,

    created_at timestamp not null default now(),
    updated_at timestamp not null default now(),
    deleted_at timestamp null,

    constraint fk_commission_rules_company
        foreign key (company_id)
        references public.companies(id),

    constraint fk_commission_rules_user
            foreign key (user_id)
            references public.users(id),

    constraint fk_commission_rules_position
            foreign key (position_id)
            references public.positions(id)
);

create index if not exists idx_commission_rules_company_id
    on public.commission_rules(company_id);

create index if not exists idx_commission_rules_user_id
    on public.commission_rules(user_id);

create index if not exists idx_commission_rules_position_id
    on public.commission_rules(position_id);

create index if not exists idx_commission_rules_deleted_at
    on public.commission_rules(deleted_at);

create index if not exists idx_commission_rules_active
    on public.commission_rules(active);