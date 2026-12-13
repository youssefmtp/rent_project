package com.bfb.rental.interfaces.rest.contrats;

import com.bfb.rental.business.contrats.ContractsService;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/contracts")
@RequiredArgsConstructor
public class ContractsController {
    private final ContractsService service;
    private final ContractDtoMapper mapper;

    @GetMapping
    public List<ContractDto> findAll() {
        return service.findAll().stream().map(mapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ContractDto findById(@PathVariable UUID id) {
        return mapper.toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ContractDto create(@Valid @RequestBody ContractDto dto) {
        return mapper.toDto(service.create(mapper.toModel(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @PatchMapping("/{id}")
    public ContractDto changeStatus(@PathVariable UUID id, @Valid @RequestBody ContractStatusDto dto) {
        return mapper.toDto(switch (dto.status()) {
            case EN_COURS -> service.start(id);
            case TERMINE -> service.returnVehicle(id);
            case ANNULE -> service.cancel(id);
            case EN_ATTENTE, EN_RETARD ->
                    throw new BusinessRuleException("Ce statut ne peut pas être demandé");
        });
    }
}
