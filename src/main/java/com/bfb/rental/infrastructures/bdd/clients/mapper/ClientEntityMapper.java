package com.bfb.rental.infrastructures.bdd.clients.mapper;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientEntityMapper {
    public ClientEntity toEntity(Client c) {
        ClientEntity e = new ClientEntity();
        e.setId(c.getId());
        e.setName(c.getName());
        e.setFirstName(c.getFirstName());
        e.setDateOfBirth(c.getDateOfBirth());
        e.setLicenseNumber(c.getLicenseNumber());
        e.setAdresse(c.getAdresse());
        return e;
    }

    public Client toModel(ClientEntity e) {
        return Client.builder()
                .id(e.getId())
                .name(e.getName())
                .firstName(e.getFirstName())
                .dateOfBirth(e.getDateOfBirth())
                .licenseNumber(e.getLicenseNumber())
                .adresse(e.getAdresse())
                .build();
    }
}
