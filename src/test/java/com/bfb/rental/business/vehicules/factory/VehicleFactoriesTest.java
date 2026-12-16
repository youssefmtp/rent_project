package com.bfb.rental.business.vehicules.factory;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleType;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class VehicleFactoriesTest {
    private final CarFactory carFactory = new CarFactory();
    private final MotorcycleFactory motorcycleFactory = new MotorcycleFactory();
    private final VehicleFactoryRegistry registry =
            new VehicleFactoryRegistry(List.of(carFactory, motorcycleFactory));

    private VehicleSpec spec(VehicleType type, Integer doors, Integer cc) {
        return new VehicleSpec(type, "Renault", "Clio", "Essence", "Bleu", "AA-123-BB",
                LocalDate.of(2025, 1, 10), doors, cc);
    }

    @Test
    void carFactoryBuildsACar() {
        Vehicle vehicle = carFactory.create(spec(VehicleType.CAR, 5, null));
        Car car = assertInstanceOf(Car.class, vehicle);
        assertEquals(5, car.getDoorCount());
        assertEquals("Renault", car.getBrand());
        assertEquals(VehicleType.CAR, car.getType());
    }

    @Test
    void carFactoryRequiresTheNumberOfDoors() {
        assertThrows(BusinessRuleException.class, () -> carFactory.create(spec(VehicleType.CAR, null, 600)));
        assertThrows(BusinessRuleException.class, () -> carFactory.create(spec(VehicleType.CAR, 0, null)));
    }

    @Test
    void motorcycleFactoryBuildsAMotorcycle() {
        Vehicle vehicle = motorcycleFactory.create(spec(VehicleType.MOTORCYCLE, null, 689));
        Motorcycle motorcycle = assertInstanceOf(Motorcycle.class, vehicle);
        assertEquals(689, motorcycle.getDisplacementCc());
        assertEquals(VehicleType.MOTORCYCLE, motorcycle.getType());
    }

    @Test
    void motorcycleFactoryRequiresTheDisplacement() {
        assertThrows(BusinessRuleException.class,
                () -> motorcycleFactory.create(spec(VehicleType.MOTORCYCLE, 5, null)));
    }

    @Test
    void registryPicksTheFactoryMatchingTheType() {
        assertInstanceOf(Car.class, registry.create(spec(VehicleType.CAR, 3, null)));
        assertInstanceOf(Motorcycle.class, registry.create(spec(VehicleType.MOTORCYCLE, null, 125)));
    }

    @Test
    void registryRefusesATypeWithoutFactory() {
        VehicleFactoryRegistry onlyCars = new VehicleFactoryRegistry(List.of(carFactory));
        assertThrows(BusinessRuleException.class,
                () -> onlyCars.create(spec(VehicleType.MOTORCYCLE, null, 125)));
    }

    @Test
    void registryRefusesTwoFactoriesForTheSameType() {
        assertThrows(IllegalStateException.class,
                () -> new VehicleFactoryRegistry(List.of(carFactory, new CarFactory())));
    }
}
