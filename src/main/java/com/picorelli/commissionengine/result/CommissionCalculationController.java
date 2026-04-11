package com.picorelli.commissionengine.result;

import com.picorelli.commissionengine.result.dto.CommissionResultResponse;
import com.picorelli.commissionengine.commission.result.entity.CommissionResultEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
public class CommissionCalculationController {
    private final CommissionCalculationService service;

    public  CommissionCalculationController(CommissionCalculationService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('COMMISSION_RESULTS.RECALC')")
    @PostMapping("/commission-cycles/{id}/calculate")
    public void calculate(@PathVariable UUID id) {
        service.calculate(id);
    }

    @PreAuthorize("hasAuthority('CAMMISSION_RESULTS.VIEW')")
    @GetMapping("/commission-rusults")
    public List<CommissionResultResponse> list(@RequestParam UUID cycleId) {
        return service.list(cycleId)
                .stream()
                .map(this::toResponse)
                .toList();
    }

    private CommissionResultResponse toResponse(CommissionResultEntity entity) {
        return new CommissionResultResponse(
                entity.getId(),
                entity.getUserId(),
                entity.getCycleId(),
                entity.getBaseValue(),
                entity.getCalculatedValue(),
                entity.getRuleId(),
                entity.getRuleSnapshot()
        );
    }
}
