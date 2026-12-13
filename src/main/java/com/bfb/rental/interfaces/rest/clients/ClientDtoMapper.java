package com.bfb.rental.interfaces.rest.clients;

import com.bfb.rental.business.clients.model.Client;
import org.springframework.stereotype.Component;

@Component
public class ClientDtoMapper {
    public Client toModel(ClientDto d) {
        return Client.builder().lastName(d.lastName()).firstName(d.firstName())
                .birthDate(d.birthDate()).licenseNumber(d.licenseNumber()).adress(d.address()).build();
    }

    public ClientDto toDto(Client c) {
        return new ClientDto(c.getId(), c.getLastName(), c.getFirstName(),
                c.getBirthDate(), c.getLicenseNumber(), c.getAdress());
    }
}
