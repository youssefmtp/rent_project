package com.bfb.rental.business.clients.validators;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.model.ValidatorResult;

public interface ClientValidator {
    ValidatorResult validate(Client client);

    default ValidatorResult validateUpdate(Client current, Client updated) {
        return validate(updated);
    }
}
