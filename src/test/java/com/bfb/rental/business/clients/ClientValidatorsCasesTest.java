package com.bfb.rental.business.clients;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.clients.validators.*;
import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ClientValidatorsCasesTest {
    private final ClientsBddService clients = mock(ClientsBddService.class);
    private final LocalDate birth = LocalDate.of(1990, 5, 1);
    private final Client client = Client.builder().lastName("DURAND").firstName("ALICE")
            .birthDate(birth).licenseNumber("AB123").build();
    private final UniqueIdentityValidator identity = new UniqueIdentityValidator(clients);
    private final UniqueLicenseValidator license = new UniqueLicenseValidator(clients);
    private final AdultValidator adult = new AdultValidator(
            Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC));

    // --- UniqueIdentityValidator

    @Test
    void identityAcceptsNewClient() {
        when(clients.exists("DURAND", "ALICE", birth)).thenReturn(false);
        assertTrue(identity.validate(client).errors().isEmpty());
    }

    @Test
    void identityErrorMessageIsExplicit() {
        when(clients.exists("DURAND", "ALICE", birth)).thenReturn(true);
        assertEquals(java.util.List.of("Ce client existe déjà"), identity.validate(client).errors());
    }

    @Test
    void identityUpdateUnchangedSkipsLookup() {
        ValidatorResult result = identity.validateUpdate(client, client.toBuilder().adress("1 rue X").build());
        assertTrue(result.errors().isEmpty());
        verifyNoInteractions(clients);
    }

    @Test
    void identityUpdateRechecksWhenLastNameChanges() {
        Client updated = client.toBuilder().lastName("MARTIN").build();
        when(clients.exists("MARTIN", "ALICE", birth)).thenReturn(true);
        assertFalse(identity.validateUpdate(client, updated).errors().isEmpty());
    }

    @Test
    void identityUpdateRechecksWhenFirstNameChanges() {
        Client updated = client.toBuilder().firstName("CLARA").build();
        when(clients.exists("DURAND", "CLARA", birth)).thenReturn(false);
        assertTrue(identity.validateUpdate(client, updated).errors().isEmpty());
        verify(clients).exists("DURAND", "CLARA", birth);
    }

    @Test
    void identityUpdateRechecksWhenBirthDateChanges() {
        LocalDate other = LocalDate.of(1991, 5, 1);
        Client updated = client.toBuilder().birthDate(other).build();
        when(clients.exists("DURAND", "ALICE", other)).thenReturn(true);
        assertFalse(identity.validateUpdate(client, updated).errors().isEmpty());
    }

    // --- UniqueLicenseValidator

    @Test
    void licenseAcceptsNewNumber() {
        when(clients.licenseExists("AB123")).thenReturn(false);
        assertTrue(license.validate(client).errors().isEmpty());
    }

    @Test
    void licenseErrorMessageIsExplicit() {
        when(clients.licenseExists("AB123")).thenReturn(true);
        assertEquals(java.util.List.of("Ce numéro de permis est déjà utilisé"),
                license.validate(client).errors());
    }

    @Test
    void licenseUpdateRefusesChangeToExistingNumber() {
        Client updated = client.toBuilder().licenseNumber("ZZ999").build();
        when(clients.licenseExists("ZZ999")).thenReturn(true);
        assertFalse(license.validateUpdate(client, updated).errors().isEmpty());
    }

    @Test
    void licenseUpdateAcceptsChangeToFreeNumber() {
        Client updated = client.toBuilder().licenseNumber("ZZ999").build();
        when(clients.licenseExists("ZZ999")).thenReturn(false);
        assertTrue(license.validateUpdate(client, updated).errors().isEmpty());
    }

    // --- AdultValidator

    @Test
    void adultErrorMessageIsExplicit() {
        Client minor = client.toBuilder().birthDate(LocalDate.of(2010, 1, 1)).build();
        assertEquals(java.util.List.of("Le client doit être majeur"), adult.validate(minor).errors());
    }

    @Test
    void adultUpdateUsesDefaultValidateUpdate() {
        Client minor = client.toBuilder().birthDate(LocalDate.of(2010, 1, 1)).build();
        assertFalse(adult.validateUpdate(client, minor).errors().isEmpty());
        assertTrue(adult.validateUpdate(minor, client).errors().isEmpty());
    }
}
