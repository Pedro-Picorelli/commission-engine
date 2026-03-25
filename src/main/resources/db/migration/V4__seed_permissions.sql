-- V4__seed_permissions.sql

-- Helpers: insere se não existir (idempotente via unique)
-- (Postgres: ON CONFLICT DO NOTHING)

-- USERS
insert into public.permissions (resource, action, description)
values
    ('USERS', 'VIEW',   'Visualizar usuários'),
    ('USERS', 'EDIT',   'Criar/editar usuários'),
    ('USERS', 'DELETE', 'Excluir/desativar usuários')
    on conflict (resource, action) do nothing;

-- POSITIONS (cargos/funções)
insert into public.permissions (resource, action, description)
values
    ('POSITIONS', 'VIEW',   'Visualizar cargos/funções'),
    ('POSITIONS', 'EDIT',   'Criar/editar cargos/funções'),
    ('POSITIONS', 'DELETE', 'Excluir cargos/funções')
    on conflict (resource, action) do nothing;

-- PERMISSION GROUPS (grupos de permissão)
insert into public.permissions (resource, action, description)
values
    ('PERMISSION_GROUPS', 'VIEW',   'Visualizar grupos de permissão'),
    ('PERMISSION_GROUPS', 'EDIT',   'Criar/editar grupos de permissão e seus vínculos'),
    ('PERMISSION_GROUPS', 'DELETE', 'Excluir grupos de permissão')
    on conflict (resource, action) do nothing;

-- COMMISSION CYCLES (ciclos/competência)
insert into public.permissions (resource, action, description)
values
    ('COMMISSION_CYCLES', 'VIEW',   'Visualizar ciclos de comissão'),
    ('COMMISSION_CYCLES', 'EDIT',   'Criar/editar ciclos de comissão'),
    ('COMMISSION_CYCLES', 'DELETE', 'Excluir ciclos de comissão'),
    ('COMMISSION_CYCLES', 'CLOSE',  'Fechar ciclo de comissão')
    on conflict (resource, action) do nothing;

-- METRICS DEFINITIONS
insert into public.permissions (resource, action, description)
values
    ('METRICS', 'VIEW',   'Visualizar definições de métricas'),
    ('METRICS', 'EDIT',   'Criar/editar definições de métricas'),
    ('METRICS', 'DELETE', 'Excluir definições de métricas')
    on conflict (resource, action) do nothing;

-- USERS METRICS (valores por ciclo)
insert into public.permissions (resource, action, description)
values
    ('USER_METRICS', 'VIEW',   'Visualizar métricas dos usuários'),
    ('USER_METRICS', 'EDIT',   'Inserir/editar métricas dos usuários'),
    ('USER_METRICS', 'DELETE', 'Excluir métricas dos usuários')
    on conflict (resource, action) do nothing;

-- COMMISSION RULES
insert into public.permissions (resource, action, description)
values
    ('COMMISSION_RULES', 'VIEW',   'Visualizar regras de comissão'),
    ('COMMISSION_RULES', 'EDIT',   'Criar/editar regras de comissão'),
    ('COMMISSION_RULES', 'DELETE', 'Excluir regras de comissão')
    on conflict (resource, action) do nothing;

-- COMMISSION RESULTS
insert into public.permissions (resource, action, description)
values
    ('COMMISSION_RESULTS', 'VIEW',    'Visualizar resultados de comissão'),
    ('COMMISSION_RESULTS', 'RECALC',  'Recalcular resultados de comissão'),
    ('COMMISSION_RESULTS', 'DELETE',  'Excluir resultados de comissão')
    on conflict (resource, action) do nothing;

-- SPREADSHEETS IMPORTS
insert into public.permissions (resource, action, description)
values
    ('SPREADSHEET_IMPORTS', 'VIEW',    'Visualizar importações de planilhas'),
    ('SPREADSHEET_IMPORTS', 'UPLOAD',  'Enviar planilhas'),
    ('SPREADSHEET_IMPORTS', 'PROCESS', 'Processar planilhas'),
    ('SPREADSHEET_IMPORTS', 'DELETE',  'Excluir importações de planilhas')
    on conflict (resource, action) do nothing;

-- (Opcional) COMPANIES - normalmente só "admin do sistema"
insert into public.permissions (resource, action, description)
values
    ('COMPANIES', 'VIEW',   'Visualizar empresas'),
    ('COMPANIES', 'EDIT',   'Criar/editar empresas'),
    ('COMPANIES', 'DELETE', 'Excluir empresas')
    on conflict (resource, action) do nothing;