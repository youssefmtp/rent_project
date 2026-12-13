package com.bfb.rental.business.clients.validators;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class UniqueLicenseValidator implements ClientValidator {
    private final ClientsBddService clients;

    public ValidatorResult validate(Client client) {
        return clients.licenseExists(client.getLicenseNumber())
                ? ValidatorResult.error("Ce numéro de permis est déjà utilisé")
                : ValidatorResult.ok();
    }

    @Override
    public ValidatorResult validateUpdate(Client current, Client updated) {
        return current.getLicenseNumber().equals(updated.getLicenseNumber())
                ? ValidatorResult.ok() : validate(updated);
    }
}
