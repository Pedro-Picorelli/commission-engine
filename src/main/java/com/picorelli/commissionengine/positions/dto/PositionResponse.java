package com.picorelli.commissionengine.positions.dto;

import java.util.UUID;

public record PositionResponse(
        UUID id,
        String name,
        String description
) {
}
