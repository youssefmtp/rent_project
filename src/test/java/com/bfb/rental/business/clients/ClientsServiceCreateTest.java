package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ClientsServiceCreateTest {
    private final ClientsBddService clients = mock(ClientsBddService.class);
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final ClientsServiceValidator validator = mock(ClientsServiceValidator.class);
    private final ClientsService service = new ClientsService(clients, validator, contracts);

    private final UUID id = UUID.randomUUID();
    private final Client client = Client.builder().id(id).lastName(" durand ")
            .firstName("alice").licenseNumber("ab123").build();

    @Test
    void createNormalizesValidatesAndSaves() {
        when(clients.save(any())).thenAnswer(i -> i.getArgument(0));
        Client created = service.create(client);
        verify(validator).validate(any());
        assertNull(created.getId());
        assertEquals("DURAND", created.getLastName());
        assertEquals("AB123", created.getLicenseNumber());
    }

    @Test
    void findAllDelegatesToTheDatabaseService() {
        when(clients.findAll()).thenReturn(List.of(client));
        assertEquals(1, service.findAll().size());
    }

    @Test
    void findByIdThrowsWhenMissing() {
        when(clients.findById(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.findById(id));
    }

    @Test
    void deletesClientWithoutContracts() {
        when(clients.findById(id)).thenReturn(Optional.of(client));
        when(contracts.existsForClient(id)).thenReturn(false);
        service.delete(id);
        verify(clients).delete(id);
    }
}
