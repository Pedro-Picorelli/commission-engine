package com.picorelli.commissionengine.positions.dto;

import jakarta.validation.constraints.NotBlank;

public record UpdatePositionRequest(
        @NotBlank(message = "Name is required")
        String name,
        String description
) {
}
