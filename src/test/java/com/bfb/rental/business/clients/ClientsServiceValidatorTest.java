package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.clients.validators.ClientValidator;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.model.ValidatorResult;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientsServiceValidatorTest {
    private final Client client = Client.builder().build();

    private ClientsServiceValidator with(ValidatorResult... results) {
        List<ClientValidator> validators = java.util.Arrays.stream(results).map(r -> {
            ClientValidator v = mock(ClientValidator.class);
            when(v.validate(any())).thenReturn(r);
            when(v.validateUpdate(any(), any())).thenReturn(r);
            return v;
        }).toList();
        return new ClientsServiceValidator(validators);
    }

    @Test
    void updateRefusedWhenAValidatorFails() {
        ClientsServiceValidator validator = with(ValidatorResult.error("A"));
        assertThrows(BusinessRuleException.class, () -> validator.validateUpdate(client, client));
    }
}
