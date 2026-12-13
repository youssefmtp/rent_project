package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.clients.validators.ClientValidator;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ClientsServiceValidator {
    private final List<ClientValidator> validators;

    public void validate(Client client) {
        List<String> errors = validators.stream()
                .flatMap(v -> v.validate(client).errors().stream()).toList();
        if (!errors.isEmpty()) throw new BusinessRuleException(errors);
    }

    public void validateUpdate(Client current, Client updated) {
        List<String> errors = validators.stream()
                .flatMap(v -> v.validateUpdate(current, updated).errors().stream()).toList();
        if (!errors.isEmpty()) throw new BusinessRuleException(errors);
    }
}
