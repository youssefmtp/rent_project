package com.bfb.rental.infrastructures.bdd.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.infrastructures.bdd.clients.mapper.ClientEntityMapper;
import com.bfb.rental.infrastructures.bdd.clients.repositories.ClientRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@RequiredArgsConstructor
@Service
public class ClientsBddService {
    private final ClientRepository repository;
    private final ClientEntityMapper mapper;

    public Client save(Client client) {
        return mapper.toModel(repository.save(mapper.toEntity(client)));
    }

    public Optional<Client> find(UUID id) {
        return repository.findById(id).map(mapper::toModel);
    }

    public List<Client> lister() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    public boolean exist(String name, String firstName, LocalDate dateOfBirth) {
        return repository.existsByNameIgnoreCaseAndFirstNameIgnoreCaseAndDateOfBirth(
                name, firstName, dateOfBirth);
    }

    public boolean permitExists(String licenceNumber) {
        return repository.existsByLicenseNumber(licenceNumber);
    }
}
