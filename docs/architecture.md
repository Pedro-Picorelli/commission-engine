# Arquitetura do Sistema

## 🧩 Visão geral

O sistema segue arquitetura modular baseada em domínio:

* user
* permission
* metrics
* commission

---

## 🔐 Segurança

* JWT (Supabase)
* Spring Security Resource Server

---

## 🏢 Multi-tenant

Cada requisição possui:

* `company_id` no JWT
* armazenado no `TenantContext`

---

## 🗄️ Banco

* PostgreSQL
* versionamento com Flyway

---

## 🔄 Fluxo

1. Login (Supabase)
2. JWT validado
3. Tenant identificado
4. Permissões carregadas
5. Request executado
