package com.bfb.rental.business.clients.validators;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniqueIdentityValidator implements ClientValidator {
    private final ClientsBddService clients;

    public ValidatorResult validate(Client client) {
        return clients.exists(client.getLastName(), client.getFirstName(), client.getBirthDate())
                ? ValidatorResult.error("Ce client existe déjà")
                : ValidatorResult.ok();
    }

    @Override
    public ValidatorResult validateUpdate(Client current, Client updated) {
        boolean unchanged = current.getLastName().equals(updated.getLastName())
                && current.getFirstName().equals(updated.getFirstName())
                && current.getBirthDate().equals(updated.getBirthDate());
        return unchanged ? ValidatorResult.ok() : validate(updated);
    }
}
