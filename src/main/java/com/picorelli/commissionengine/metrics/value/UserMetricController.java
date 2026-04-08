package com.picorelli.commissionengine.metrics.value;

import com.picorelli.commissionengine.metrics.value.dto.UserMetricResponse;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("user-metrics")
public class UserMetricController {

    private final UserMetricService service;

    public UserMetricController(UserMetricService service) {
        this.service = service;
    }

    private UserMetricResponse toResponse(UserMetricEntity entity) {
        return new UserMetricResponse(
                entity.getUserId(),
                entity.getUserId(),
                entity.getCycleId(),
                entity.getMetricCode(),
                entity.getNumericValue(),
                entity.getBooleanValue()
        );
    }
}
