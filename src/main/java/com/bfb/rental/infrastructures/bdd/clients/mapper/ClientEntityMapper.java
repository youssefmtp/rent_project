package com.bfb.rental.infrastructures.bdd.clients.mapper;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import org.springframework.stereotype.Component;

@Component
public class ClientEntityMapper {
    public ClientEntity toEntity(Client c) {
        ClientEntity e = new ClientEntity();
        e.setId(c.getId());
        e.setLastName(c.getLastName());
        e.setFirstName(c.getFirstName());
        e.setBirthDate(c.getBirthDate());
        e.setLicenseNumber(c.getLicenseNumber());
        e.setAdress(c.getAdress());
        return e;
    }

    public Client toModel(ClientEntity e) {
        return Client.builder()
                .id(e.getId())
                .lastName(e.getLastName())
                .firstName(e.getFirstName())
                .birthDate(e.getBirthDate())
                .licenseNumber(e.getLicenseNumber())
                .adress(e.getAdress())
                .build();
    }
}
