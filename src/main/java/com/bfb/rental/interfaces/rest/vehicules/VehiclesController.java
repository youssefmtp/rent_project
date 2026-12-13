package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.VehiclesService;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/vehicles")
@RequiredArgsConstructor
public class VehiclesController {
    private final VehiclesService service;
    private final VehicleDtoMapper mapper;

    @GetMapping
    public List<VehicleDto> findAll() {
        return service.findAll().stream().map(mapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public VehicleDto findById(@PathVariable UUID id) {
        return mapper.toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public VehicleDto create(@Valid @RequestBody VehicleDto dto) {
        return mapper.toDto(service.create(mapper.toModel(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @PutMapping("/{id}")
    public VehicleDto update(@PathVariable UUID id, @Valid @RequestBody VehicleDto dto) {
        return mapper.toDto(service.update(id, mapper.toModel(dto)));
    }
    @PatchMapping("/{id}")
    public VehicleDto changeStatus(@PathVariable UUID id, @Valid @RequestBody VehicleStatusDto dto) {
        return mapper.toDto(switch (dto.status()) {
            case EN_PANNE -> service.declareBreakdown(id);
            case DISPONIBLE -> service.repair(id);
            case EN_LOCATION -> throw new BusinessRuleException("Ce statut est géré par les contrats");
        });
    }
}
