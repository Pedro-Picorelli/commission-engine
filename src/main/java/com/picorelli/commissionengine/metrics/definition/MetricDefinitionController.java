package com.picorelli.commissionengine.metrics.definition;

import com.picorelli.commissionengine.metrics.definition.dto.CreateMetricDefinitionRequest;
import com.picorelli.commissionengine.metrics.definition.dto.MetricDefinitionResponse;
import com.picorelli.commissionengine.metrics.definition.dto.UpdateMetricDefinitionRequest;
import com.picorelli.commissionengine.metrics.definition.entity.MetricDefinitionEntity;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@Controller
@RestController("metric-definitions")
public class MetricDefinitionController {

    private final MetricDefinitionService service;

    public MetricDefinitionController(MetricDefinitionService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('METRICS.VIEW')")
    @GetMapping
    public List<MetricDefinitionResponse> list() {
        return service.listCurrentCompanyMetrics()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    @PreAuthorize("hasAuthority('METRICS.EDIT')")
    @PostMapping MetricDefinitionResponse create(@Valid @RequestBody CreateMetricDefinitionRequest request) {
        return toResponse(service.create(request));
    }

    @PreAuthorize("hasAuthority('METRICS.EDIT')")
    @PutMapping("/{id}")
    public MetricDefinitionResponse update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateMetricDefinitionRequest request
            ) {
        return toResponse(service.update(id,request));
    }

    @PreAuthorize("hasAuthority('METRICS.DELETE')")
    @DeleteMapping("/{id}")
    public void deleted(@PathVariable UUID id) {
        service.delete(id);
    }

    private MetricDefinitionResponse toResponse(MetricDefinitionEntity entity) {
        return new MetricDefinitionResponse(
                entity.getId(),
                entity.getCode(),
                entity.getType(),
                entity.getDescription()
        );
    }
}
