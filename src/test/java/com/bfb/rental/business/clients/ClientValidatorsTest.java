package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.clients.validators.*;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientValidatorsTest {
    private final ClientsBddService clients = mock(ClientsBddService.class);
    private final LocalDate birth = LocalDate.of(1990, 5, 1);
    private final Client client = Client.builder().lastName("DURAND").firstName("ALICE")
            .birthDate(birth).licenseNumber("AB123").build();

    @Test
    void refusesExistingIdentity() {
        when(clients.exists("DURAND", "ALICE", birth)).thenReturn(true);
        assertFalse(new UniqueIdentityValidator(clients).validate(client).errors().isEmpty());
    }

    @Test
    void refusesExistingLicense() {
        when(clients.licenseExists("AB123")).thenReturn(true);
        assertFalse(new UniqueLicenseValidator(clients).validate(client).errors().isEmpty());
    }

    @Test
    void allowsUpdateWithUnchangedLicense() {
        when(clients.licenseExists("AB123")).thenReturn(true);
        assertTrue(new UniqueLicenseValidator(clients).validateUpdate(client, client).errors().isEmpty());
    }
}
