package com.bfb.rental.business.contrats;

import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.validators.*;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContractValidatorsTest {
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
    private final LocalDate today = LocalDate.now(clock);

    private Contract contract(LocalDate start, LocalDate end) {
        return Contract.builder().clientId(UUID.randomUUID()).vehicleId(UUID.randomUUID())
                .dateStart(start).dateEnd(end).build();
    }

    @Test
    void refusesBrokenVehicle() {
        VehiclesBddService vehicles = mock(VehiclesBddService.class);
        Contract contract = contract(today, today);
        when(vehicles.findById(contract.getVehicleId())).thenReturn(Optional.of(
                Car.builder().status(VehicleStatus.EN_PANNE).build()));
        assertFalse(new BrokenVehicleValidator(vehicles).validate(contract).errors().isEmpty());
    }

    @Test
    void refusesStartDateInThePast() {
        Contract contract = contract(today.minusDays(1), today);
        assertFalse(new DatesValidator(clock).validate(contract).errors().isEmpty());
    }

    @Test
    void refusesEndBeforeStart() {
        Contract contract = contract(today.plusDays(2), today.plusDays(1));
        assertFalse(new DatesValidator(clock).validate(contract).errors().isEmpty());
    }

    @Test
    void refusesLateClient() {
        ContractsBddService contracts = mock(ContractsBddService.class);
        Contract contract = contract(today, today);
        when(contracts.hasLateContract(contract.getClientId())).thenReturn(true);
        assertFalse(new LateClientValidator(contracts).validate(contract).errors().isEmpty());
    }
}
