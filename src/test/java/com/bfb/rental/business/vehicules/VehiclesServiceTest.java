package com.bfb.rental.business.vehicules;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import com.bfb.rental.infrastructures.events.vehicules.VehicleEventPublisher;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

class VehiclesServiceTest {
    private final VehiclesBddService vehicles = mock(VehiclesBddService.class);
    private final VehiclesService service = new VehiclesService(vehicles,
            mock(VehicleEventPublisher.class), mock(ContractsBddService.class));

    @Test
    void refusesExistingRegistration() {
        when(vehicles.registrationExists("AA-123-BB")).thenReturn(true);
        Vehicle vehicle = Car.builder().registrationNumber(" aa-123-bb ").build();

        assertThrows(BusinessRuleException.class, () -> service.create(vehicle));
        verify(vehicles, never()).save(any());
    }
}
