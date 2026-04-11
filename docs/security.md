# Segurança

## 🔐 Autenticação

* Supabase Auth
* JWT

---

## 🧠 Autorização

Baseada em:

* permission_groups
* permissions

Formato:

```
RESOURCE.ACTION
```

Exemplo:

```
USERS.VIEW
COMMISSION_RESULTS.RECALC
```

---

## ⚙️ Spring Security

Uso:

```java
@PreAuthorize("hasAuthority('PERM_USERS.VIEW')")
```
