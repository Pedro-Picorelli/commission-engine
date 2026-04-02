package com.picorelli.commissionengine.metrics.definition.dto;

import com.picorelli.commissionengine.metrics.definition.entity.MetricType;

import java.util.UUID;

public record MetricDefinitionResponse(
        UUID id,
        String code,
        MetricType type,
        String description
) {
}
