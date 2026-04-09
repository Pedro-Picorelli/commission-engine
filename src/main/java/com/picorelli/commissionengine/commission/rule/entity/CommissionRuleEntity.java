package com.picorelli.commissionengine.commission.rule.entity;

import jakarta.persistence.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "commission_rules")
public class CommissionRuleEntity {

    @GeneratedValue
    @Id
    UUID id;

    @Column(name = "company_id", nullable = false)
    UUID companyId;

    @Enumerated(EnumType.STRING)
    @Column(name = "applies_to_type", nullable = false)
    private CommissionRuleApplyType appliesToType;

    @Column(name = "user_id")
    private UUID userId;

    @Column(name = "position_id")
    private UUID positionId;

    @Enumerated(EnumType.STRING)
    @Column(name = "rule_type", nullable = false)
    private CommissionRuleType ruleType;

    @Column(name = "base_metric_code")
    private String baseMetricCode;

    @Column(name = "target_metric_code")
    private String targetMetricCode;

    private BigDecimal percentage;
    private BigDecimal fixedAmount;
    private BigDecimal targetValue;
    private BigDecimal minValue;
    private BigDecimal maxValue;
    private BigDecimal bonusPercentage;

    private LocalDate validFrom;
    private LocalDate validTo;

    @Column(nullable = false)
    private Integer priority;

    @Column(nullable = false)
    private Boolean active;

    @Column(name = "created_at", nullable = false, updatable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @Column(name = "deleted_at")
    private Instant deletedAt;

//    @PrePersist
//    void onCreate() {
//        Instant now = Instant.now();
//
//        if (id == null) {
//            id = UUID.randomUUID();
//        }
//
//        if (priority == null) {
//            priority = 0;
//        }
//
//        if (active == null) {
//            active = true;
//        }
//
//        createdAt = now;
//        updatedAt = now;
//    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public UUID getCompanyId() {
        return companyId;
    }

    public void setCompanyId(UUID companyId) {
        this.companyId = companyId;
    }

    public CommissionRuleApplyType getAppliesToType() {
        return appliesToType;
    }

    public void setAppliesToType(CommissionRuleApplyType appliesToType) {
        this.appliesToType = appliesToType;
    }

    public UUID getUserId() {
        return userId;
    }

    public void setUserId(UUID userId) {
        this.userId = userId;
    }

    public UUID getPositionId() {
        return positionId;
    }

    public void setPositionId(UUID positionId) {
        this.positionId = positionId;
    }

    public CommissionRuleType getRuleType() {
        return ruleType;
    }

    public void setRuleType(CommissionRuleType ruleType) {
        this.ruleType = ruleType;
    }

    public String getBaseMetricCode() {
        return baseMetricCode;
    }

    public void setBaseMetricCode(String baseMetricCode) {
        this.baseMetricCode = baseMetricCode;
    }

    public String getTargetMetricCode() {
        return targetMetricCode;
    }

    public void setTargetMetricCode(String targetMetricCode) {
        this.targetMetricCode = targetMetricCode;
    }

    public BigDecimal getPercentage() {
        return percentage;
    }

    public void setPercentage(BigDecimal percentage) {
        this.percentage = percentage;
    }

    public BigDecimal getFixedAmount() {
        return fixedAmount;
    }

    public void setFixedAmount(BigDecimal fixedAmount) {
        this.fixedAmount = fixedAmount;
    }

    public BigDecimal getTargetValue() {
        return targetValue;
    }

    public void setTargetValue(BigDecimal targetValue) {
        this.targetValue = targetValue;
    }

    public BigDecimal getMinValue() {
        return minValue;
    }

    public void setMinValue(BigDecimal minValue) {
        this.minValue = minValue;
    }

    public BigDecimal getMaxValue() {
        return maxValue;
    }

    public void setMaxValue(BigDecimal maxValue) {
        this.maxValue = maxValue;
    }

    public BigDecimal getBonusPercentage() {
        return bonusPercentage;
    }

    public void setBonusPercentage(BigDecimal bonusPercentage) {
        this.bonusPercentage = bonusPercentage;
    }

    public LocalDate getValidFrom() {
        return validFrom;
    }

    public void setValidFrom(LocalDate validFrom) {
        this.validFrom = validFrom;
    }

    public LocalDate getValidTo() {
        return validTo;
    }

    public void setValidTo(LocalDate validTo) {
        this.validTo = validTo;
    }

    public Integer getPriority() {
        return priority;
    }

    public void setPriority(Integer priority) {
        this.priority = priority;
    }

    public Boolean getActive() {
        return active;
    }

    public void setActive(Boolean active) {
        this.active = active;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Instant createdAt) {
        this.createdAt = createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public void setUpdatedAt(Instant updatedAt) {
        this.updatedAt = updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }

    public void setDeletedAt(Instant deletedAt) {
        this.deletedAt = deletedAt;
    }
}
