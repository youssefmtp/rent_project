package com.bfb.rental.business.contrats;

import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ContractsServiceCreateTest {
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final ClientsBddService clients = mock(ClientsBddService.class);
    private final VehiclesBddService vehicles = mock(VehiclesBddService.class);
    private final ContractsServiceValidator validator = mock(ContractsServiceValidator.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
    private final ContractsService service =
            new ContractsService(contracts, clients, vehicles, validator, clock);

    private final LocalDate today = LocalDate.now(clock);
    private final UUID clientId = UUID.randomUUID();
    private final UUID vehicleId = UUID.randomUUID();

    private Contract contract(ContractStatus status, LocalDate start) {
        return Contract.builder().id(UUID.randomUUID()).clientId(clientId).vehicleId(vehicleId)
                .dateStart(start).dateEnd(start.plusDays(2)).status(status).build();
    }

    private void vehicleIs(VehicleStatus status) {
        when(vehicles.findByIdWithLock(vehicleId)).thenReturn(Optional.of(
                Car.builder().id(vehicleId).status(status).build()));
    }

    @Test
    void createSavesAPendingContract() {
        when(clients.findById(clientId)).thenReturn(Optional.of(Client.builder().id(clientId).build()));
        vehicleIs(VehicleStatus.DISPONIBLE);
        service.create(contract(ContractStatus.EN_COURS, today));
        verify(validator).validate(any());
        verify(contracts).save(argThat(c -> c.getId() == null
                && c.getStatus() == ContractStatus.EN_ATTENTE));
    }

    @Test
    void createRefusesUnknownClient() {
        when(clients.findById(clientId)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class,
                () -> service.create(contract(ContractStatus.EN_ATTENTE, today)));
        verify(contracts, never()).save(any());
    }

    @Test
    void startRefusedWhenVehicleIsBroken() {
        Contract c = contract(ContractStatus.EN_ATTENTE, today);
        when(contracts.findById(c.getId())).thenReturn(Optional.of(c));
        vehicleIs(VehicleStatus.EN_PANNE);
        assertThrows(BusinessRuleException.class, () -> service.start(c.getId()));
    }

    @Test
    void startRefusedBeforeTheStartDate() {
        Contract c = contract(ContractStatus.EN_ATTENTE, today.plusDays(1));
        when(contracts.findById(c.getId())).thenReturn(Optional.of(c));
        vehicleIs(VehicleStatus.DISPONIBLE);
        assertThrows(BusinessRuleException.class, () -> service.start(c.getId()));
    }

    @Test
    void findAllAndFindByIdDelegate() {
        Contract c = contract(ContractStatus.EN_ATTENTE, today);
        when(contracts.findAll()).thenReturn(List.of(c));
        when(contracts.findById(c.getId())).thenReturn(Optional.of(c));
        assertEquals(1, service.findAll().size());
        assertEquals(c.getId(), service.findById(c.getId()).getId());
    }

    @Test
    void deletesACancelledContract() {
        Contract c = contract(ContractStatus.ANNULE, today);
        when(contracts.findById(c.getId())).thenReturn(Optional.of(c));
        service.delete(c.getId());
        verify(contracts).delete(c.getId());
    }
}
