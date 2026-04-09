package com.picorelli.commissionengine.commission.rule.controller;

import com.picorelli.commissionengine.commission.rule.CommissionRuleService;
import com.picorelli.commissionengine.commission.rule.dto.CommissionRuleResponse;
import com.picorelli.commissionengine.commission.rule.dto.UpdateCommissionRuleRequest;
import com.picorelli.commissionengine.commission.rule.entity.CommissionRuleEntity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/commission-rules")
public class CommissionRuleController {

    private final CommissionRuleService service;

    public CommissionRuleController(CommissionRuleService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('COMMISSION_RULES.VIEW')")
    @GetMapping
    public List<CommissionRuleResponse> list() {
        return service.listCurrentCompanyRules()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAuthority('COMMISSION_RULES.EDIT')")
    @PutMapping("/{id}")
    public CommissionRuleResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCommissionRuleRequest request
            ) {
        return toResponse((service.update(id, request)));
    }

    @PreAuthorize("hasAuthority('COMMISSION_RULES.EDIT')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
         service.delete(id);
    }

    private CommissionRuleResponse toResponse(CommissionRuleEntity entity) {
        return new CommissionRuleResponse(
                entity.getId(),
                entity.getAppliesToType(),
                entity.getUserId(),
                entity.getPositionId(),
                entity.getRuleType(),
                entity.getBaseMetricCode(),
                entity.getTargetMetricCode(),
                entity.getPercentage(),
                entity.getTargetValue(),
                entity.getMinValue(),
                entity.getMaxValue(),
                entity.getBonusPercentage(),
                entity.getValidFrom(),
                entity.getValidTo(),
                entity.getPriority(),
                entity.getActive()
        );
    }
}
