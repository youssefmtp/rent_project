package com.bfb.rental.business.vehicules;

import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import org.junit.jupiter.api.Test;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class VehicleCopiesTest {
    @Test
    void carCopyKeepsItsTypeAndItsOwnField() {
        Vehicle car = Car.builder().registrationNumber("AA-123-BB").status(VehicleStatus.DISPONIBLE)
                .doorCount(5).build();
        UUID id = UUID.randomUUID();

        Vehicle copy = car.withId(id).withRegistrationNumber("ZZ-999-ZZ").withStatus(VehicleStatus.EN_PANNE);

        assertEquals(5, assertInstanceOf(Car.class, copy).getDoorCount());
        assertEquals(id, copy.getId());
        assertEquals("ZZ-999-ZZ", copy.getRegistrationNumber());
        assertEquals(VehicleStatus.EN_PANNE, copy.getStatus());
        assertEquals(VehicleStatus.DISPONIBLE, car.getStatus());
    }

    @Test
    void motorcycleCopyKeepsItsTypeAndItsOwnField() {
        Vehicle motorcycle = Motorcycle.builder().registrationNumber("MM-001-TT")
                .status(VehicleStatus.DISPONIBLE).displacementCc(689).build();

        Vehicle copy = motorcycle.withStatus(VehicleStatus.EN_LOCATION);

        assertEquals(689, assertInstanceOf(Motorcycle.class, copy).getDisplacementCc());
        assertEquals(VehicleStatus.EN_LOCATION, copy.getStatus());
    }
}
