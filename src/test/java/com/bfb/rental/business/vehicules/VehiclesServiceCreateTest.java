package com.bfb.rental.business.vehicules;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import com.bfb.rental.infrastructures.events.vehicules.VehicleEventPublisher;
import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class VehiclesServiceCreateTest {
    private final VehiclesBddService vehicles = mock(VehiclesBddService.class);
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final VehicleEventPublisher publisher = mock(VehicleEventPublisher.class);
    private final VehiclesService service = new VehiclesService(vehicles, publisher, contracts);
    private final UUID id = UUID.randomUUID();

    private void given(VehicleStatus status) {
        Vehicle v = Car.builder().id(id).registrationNumber("AA-123-BB").status(status).build();
        when(vehicles.findById(id)).thenReturn(Optional.of(v));
        when(vehicles.findByIdWithLock(id)).thenReturn(Optional.of(v));
    }

    @Test
    void createNormalizesRegistrationAndMakesItAvailable() {
        when(vehicles.registrationExists("AA-123-BB")).thenReturn(false);
        service.create(Car.builder().registrationNumber(" aa-123-bb ").build());
        verify(vehicles).save(argThat(v -> v.getId() == null
                && v.getRegistrationNumber().equals("AA-123-BB")
                && v.getStatus() == VehicleStatus.DISPONIBLE));
    }

    @Test
    void declareBreakdownSavesAndPublishesTheEvent() {
        given(VehicleStatus.DISPONIBLE);
        service.declareBreakdown(id);
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.EN_PANNE));
        verify(publisher).publishBreakdown(id);
    }

    @Test
    void declareBreakdownRefusesUnknownVehicle() {
        when(vehicles.findByIdWithLock(id)).thenReturn(Optional.empty());
        assertThrows(ResourceNotFoundException.class, () -> service.declareBreakdown(id));
        verify(publisher, never()).publishBreakdown(any());
    }

    @Test
    void repairRefusedWhenNotBroken() {
        given(VehicleStatus.DISPONIBLE);
        assertThrows(BusinessRuleException.class, () -> service.repair(id));
    }

    @Test
    void repairKeepsVehicleOutWhenAContractIsLate() {
        given(VehicleStatus.EN_PANNE);
        when(contracts.hasLateContractForVehicle(id)).thenReturn(true);
        service.repair(id);
        verify(vehicles).save(argThat(v -> v.getStatus() == VehicleStatus.EN_LOCATION));
    }

    @Test
    void updateRefusesAnExistingRegistration() {
        given(VehicleStatus.DISPONIBLE);
        when(vehicles.registrationExists("ZZ-999-ZZ")).thenReturn(true);
        assertThrows(BusinessRuleException.class, () -> service.update(id,
                Car.builder().registrationNumber("zz-999-zz").build()));
    }

    @Test
    void findAllDelegates() {
        when(vehicles.findAll()).thenReturn(List.of(Car.builder().build()));
        assertEquals(1, service.findAll().size());
    }
}
