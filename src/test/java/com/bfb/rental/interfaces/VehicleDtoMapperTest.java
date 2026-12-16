package com.bfb.rental.interfaces;

import com.bfb.rental.business.vehicules.factory.CarFactory;
import com.bfb.rental.business.vehicules.factory.MotorcycleFactory;
import com.bfb.rental.business.vehicules.factory.VehicleFactoryRegistry;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleType;
import com.bfb.rental.interfaces.rest.vehicules.VehicleDto;
import com.bfb.rental.interfaces.rest.vehicules.VehicleDtoMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class VehicleDtoMapperTest {
    private final VehicleDtoMapper mapper = new VehicleDtoMapper(
            new VehicleFactoryRegistry(List.of(new CarFactory(), new MotorcycleFactory())));

    @Test
    void carDtoBecomesACar() {
        Vehicle vehicle = mapper.toModel(new VehicleDto(null, "Renault", "Clio", "Essence", "Bleu",
                "aa-123-bb", LocalDate.of(2025, 1, 10), null, VehicleType.CAR, 5, null));

        assertEquals(5, assertInstanceOf(Car.class, vehicle).getDoorCount());
    }

    @Test
    void motorcycleDtoBecomesAMotorcycle() {
        Vehicle vehicle = mapper.toModel(new VehicleDto(null, "Yamaha", "MT-07", "Essence", "Noir",
                "mm-001-tt", LocalDate.of(2025, 3, 1), null, VehicleType.MOTORCYCLE, null, 689));

        assertEquals(689, assertInstanceOf(Motorcycle.class, vehicle).getDisplacementCc());
    }

    @Test
    void dtoExposesOnlyTheFieldsOfItsType() {
        VehicleDto car = mapper.toDto(Car.builder().brand("Renault").doorCount(3).build());
        VehicleDto motorcycle = mapper.toDto(Motorcycle.builder().brand("Yamaha").displacementCc(125).build());

        assertEquals(VehicleType.CAR, car.type());
        assertEquals(3, car.doorCount());
        assertNull(car.displacementCc());
        assertEquals(VehicleType.MOTORCYCLE, motorcycle.type());
        assertEquals(125, motorcycle.displacementCc());
        assertNull(motorcycle.doorCount());
    }
}
