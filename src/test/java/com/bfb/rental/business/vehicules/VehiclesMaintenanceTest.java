package com.bfb.rental.business.vehicules;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import com.bfb.rental.infrastructures.events.vehicules.VehicleEventPublisher;
import org.junit.jupiter.api.Test;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class VehiclesMaintenanceTest {
    private final VehiclesBddService vehicles = mock(VehiclesBddService.class);
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final VehiclesService service = new VehiclesService(vehicles,
            mock(VehicleEventPublisher.class), contracts);

    private final UUID id = UUID.randomUUID();

    private Vehicle given(VehicleStatus status) {
        Vehicle vehicle = Car.builder().id(id).registrationNumber("AA-123-BB")
                .status(status).build();
        when(vehicles.findById(id)).thenReturn(Optional.of(vehicle));
        return vehicle;
    }

    @Test
    void updateCannotChangeTheStatus() {
        Vehicle current = given(VehicleStatus.EN_PANNE);
        service.update(id, ((Car) current).toBuilder().color("Rouge")
                .status(VehicleStatus.DISPONIBLE).build());
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.EN_PANNE
                && v.getColor().equals("Rouge")));
    }

    @Test
    void repairMakesTheVehicleAvailable() {
        given(VehicleStatus.EN_PANNE);
        service.repair(id);
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.DISPONIBLE));
    }

    @Test
    void refusesToDeleteVehicleWithContracts() {
        given(VehicleStatus.DISPONIBLE);
        when(contracts.existsForVehicle(id)).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.delete(id));
        verify(vehicles, never()).delete(id);
    }

    @Test
    void updateRefusesToChangeTheVehicleType() {
        given(VehicleStatus.DISPONIBLE);
        Motorcycle motorcycle = Motorcycle.builder().registrationNumber("AA-123-BB").displacementCc(600).build();
        assertThrows(BusinessRuleException.class, () -> service.update(id, motorcycle));
        verify(vehicles, never()).save(any());
    }
}
