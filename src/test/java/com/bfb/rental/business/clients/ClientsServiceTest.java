package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ClientsServiceTest {
    private final ClientsBddService clients = mock(ClientsBddService.class);
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final ClientsService service = new ClientsService(clients,
            mock(ClientsServiceValidator.class), contracts);

    private final UUID id = UUID.randomUUID();
    private final Client client = Client.builder().id(id).lastName("Durand")
            .firstName("Alice").licenseNumber("ab123").build();

    @Test
    void updateKeepsIdAndNormalizesFields() {
        when(clients.findById(id)).thenReturn(Optional.of(client));
        service.update(id, client.toBuilder().id(null).build());
        verify(clients).save(argThat(c -> id.equals(c.getId())
                && c.getLastName().equals("DURAND")
                && c.getLicenseNumber().equals("AB123")));
    }

    @Test
    void refusesToDeleteClientWithContracts() {
        when(clients.findById(id)).thenReturn(Optional.of(client));
        when(contracts.existsForClient(id)).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.delete(id));
        verify(clients, never()).delete(id);
    }
}
