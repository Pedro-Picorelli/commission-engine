# API

## 🔐 Autenticação

Header:

```
Authorization: Bearer TOKEN
```

---

## 👤 Usuário

### GET /users/me

Retorna usuário autenticado

---

## 🔐 Permissões

### GET /users/me/permissions

Lista permissões do usuário

---

## 📅 Ciclos

### POST /commission-cycles/{id}/calculate

Calcula comissão

---

## 💰 Resultados

### GET /commission-results?cycleId=UUID

Lista resultados

---

## 📊 Métricas

### POST /user-metrics

Cria métrica

---

## 📏 Regras

### POST /commission-rules

Cria regra
