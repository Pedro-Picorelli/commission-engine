package com.picorelli.commissionengine.positions;

import com.picorelli.commissionengine.positions.dto.CreatePositionRequest;
import com.picorelli.commissionengine.positions.dto.PositionResponse;
import jakarta.validation.Valid;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/positions")
public class PositioController {

    private final PositionService service;

    public PositioController(PositionService service) {
        this.service = service;
    }

    @PreAuthorize("hasAuthority('POSITIONS.VIEW')")
    @GetMapping
    public List<PositionResponse> list() {
        return service.listCurrentCompanyPositions()
                .stream()
                .map(position -> new PositionResponse(
                        position.getId(),
                        position.getName(),
                        position.getDescription()
                ))
                .toList();
    }

    @PreAuthorize("hasAuthority('POSITIONS.EDIT')")
    @PostMapping
    public PositionResponse creat(@Valid @RequestBody CreatePositionRequest request) {
        PositionEntity position = service.create(request);

        return new PositionResponse(
                position.getId(),
                position.getName(),
                position.getDescription()
        );
    }

    @PreAuthorize("hasAuthority('POSITIONS.DELETE')")
    @DeleteMapping("/{id}")
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }
}
