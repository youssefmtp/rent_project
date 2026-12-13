package com.bfb.rental.interfaces.rest.clients;

import com.bfb.rental.business.clients.ClientsService;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/v1/clients")
@RequiredArgsConstructor
public class ClientsController {
    private final ClientsService service;
    private final ClientDtoMapper mapper;

    @GetMapping
    public List<ClientDto> findAll() {
        return service.findAll().stream().map(mapper::toDto).toList();
    }

    @GetMapping("/{id}")
    public ClientDto findById(@PathVariable UUID id) {
        return mapper.toDto(service.findById(id));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ClientDto create(@Valid @RequestBody ClientDto dto) {
        return mapper.toDto(service.create(mapper.toModel(dto)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable UUID id) {
        service.delete(id);
    }

    @PutMapping("/{id}")
    public ClientDto update(@PathVariable UUID id, @Valid @RequestBody ClientDto dto) {
        return mapper.toDto(service.update(id, mapper.toModel(dto)));
    }
}
