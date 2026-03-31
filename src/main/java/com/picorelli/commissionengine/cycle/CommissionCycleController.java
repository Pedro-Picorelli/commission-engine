package com.picorelli.commissionengine.cycle;

import com.picorelli.commissionengine.cycle.dto.CommissionCycleResponse;
import com.picorelli.commissionengine.cycle.dto.CreateCommissionCycleRequest;
import com.picorelli.commissionengine.cycle.dto.UpdateCommissionCycleRequest;
import com.picorelli.commissionengine.cycle.entity.CommissionCycleEntity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/commission-cycle")
public class CommissionCycleController {

    private final CommissionCycleService service;

    public CommissionCycleController(CommissionCycleService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('COMMISSION_CYCLE.VIEW')")
    @GetMapping
    public List<CommissionCycleResponse> list() {
        return service.listCurrentCompanyCycles()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAuthority('COMMISSION_CYCLE.EDIT')")
    @PostMapping
    public CommissionCycleResponse create(@Valid @RequestBody CreateCommissionCycleRequest request) {
        return toResponse(service.create(request));
    }

    @PreAuthorize("hasAuthority('COMMISSION_CYCLE.EDIT')")
    @PutMapping("/{id}")
    public CommissionCycleResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateCommissionCycleRequest request
            ) {
        return toResponse(service.update(id, request));
    }

    @PreAuthorize("hasAuthority('COMMISSION_CYCLE.CLOSE')")
    @PostMapping("/{id}/close")
    public CommissionCycleResponse close(@PathVariable UUID id) {
        return toResponse(service.close(id));
    }

    private CommissionCycleResponse toResponse(CommissionCycleEntity entity) {
        return new CommissionCycleResponse(
                entity.getId(),
                entity.getYear(),
                entity.getMonth(),
                entity.getStatus().name(),
                entity.getClosedAt()
        );
    }
}
