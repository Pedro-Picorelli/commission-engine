package com.picorelli.commissionengine.metrics.definition.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record CreateMetricDefinitionRequest(
        @NotBlank(message = "Code is required")
        String code,

        @NotNull(message = "Type is required")
        String type,

        String description
) {
}
