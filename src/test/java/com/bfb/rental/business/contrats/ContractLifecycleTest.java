package com.bfb.rental.business.contrats;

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
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ContractLifecycleTest {
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final VehiclesBddService vehicles = mock(VehiclesBddService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
    private final ContractsService service = new ContractsService(contracts,
            mock(ClientsBddService.class), vehicles, mock(ContractsServiceValidator.class), clock);

    private Contract given(ContractStatus status, VehicleStatus vehicleStatus) {
        Contract contract = Contract.builder().id(UUID.randomUUID()).vehicleId(UUID.randomUUID())
                .dateStart(LocalDate.now(clock)).dateEnd(LocalDate.now(clock).plusDays(2))
                .status(status).build();
        when(contracts.findById(contract.getId())).thenReturn(Optional.of(contract));
        when(vehicles.findByIdWithLock(contract.getVehicleId())).thenReturn(Optional.of(
                Car.builder().id(contract.getVehicleId()).status(vehicleStatus).build()));
        return contract;
    }

    @Test
    void startRentsTheVehicle() {
        service.start(given(ContractStatus.EN_ATTENTE, VehicleStatus.DISPONIBLE).getId());
        verify(contracts).save(argThat(c -> c.getStatus() == ContractStatus.EN_COURS));
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.EN_LOCATION));
    }

    @Test
    void returnFreesTheVehicle() {
        service.returnVehicle(given(ContractStatus.EN_COURS, VehicleStatus.EN_LOCATION).getId());
        verify(contracts).save(argThat(c -> c.getStatus() == ContractStatus.TERMINE
                && LocalDate.now(clock).equals(c.getDateEffectiveReturn())));
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.DISPONIBLE));
    }

    @Test
    void breakdownEndsRunningContract() {
        Contract running = given(ContractStatus.EN_COURS, VehicleStatus.EN_PANNE);
        when(contracts.findInProgressByVehicle(running.getVehicleId())).thenReturn(List.of(running));
        service.handleBreakdown(running.getVehicleId());
        verify(contracts).save(argThat(c -> c.getStatus() == ContractStatus.TERMINE));
    }
}
