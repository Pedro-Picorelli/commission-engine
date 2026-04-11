# Regras de Negócio

## 📅 Ciclos de comissão

Representam períodos de cálculo:

* mensal
* status: OPEN / CLOSED

---

## 📊 Métricas

Tipos:

* numéricas (ex: SALES)
* booleanas (ex: GOAL_HIT)

---

## 📏 Regras

Tipos suportados:

### 1. Percentual

* base: métrica
* resultado: %

### 2. Valor fixo

* condicionado a meta

### 3. Bônus percentual

* aplicado ao atingir meta

---

## 🧮 Cálculo

Para cada usuário:

1. carrega métricas
2. aplica regras
3. salva resultados

---

## 📦 Resultado

Cada linha representa:

* uma regra aplicada
* valor calculado
