package com.bfb.rental.infrastructures.vehicules;

import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.CarEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.MotorcycleEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.mapper.VehicleEntityMapper;
import org.junit.jupiter.api.Test;
import java.time.LocalDate;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class VehicleEntityMapperTest {
    private final VehicleEntityMapper mapper = new VehicleEntityMapper();

    @Test
    void carSurvivesTheRoundTrip() {
        Vehicle car = Car.builder().id(UUID.randomUUID()).brand("Renault").model("Clio")
                .motorization("Essence").color("Bleu").registrationNumber("AA-123-BB")
                .dateAcquisition(LocalDate.of(2025, 1, 10)).status(VehicleStatus.DISPONIBLE)
                .doorCount(5).build();

        VehicleEntity entity = mapper.toEntity(car);

        CarEntity carEntity = assertInstanceOf(CarEntity.class, entity);
        assertEquals(5, carEntity.getDoorCount());
        assertEquals(car, mapper.toModel(entity));
    }

    @Test
    void motorcycleSurvivesTheRoundTrip() {
        Vehicle motorcycle = Motorcycle.builder().id(UUID.randomUUID()).brand("Yamaha").model("MT-07")
                .motorization("Essence").color("Noir").registrationNumber("MM-001-TT")
                .dateAcquisition(LocalDate.of(2025, 3, 1)).status(VehicleStatus.EN_PANNE)
                .displacementCc(689).build();

        VehicleEntity entity = mapper.toEntity(motorcycle);

        MotorcycleEntity motorcycleEntity = assertInstanceOf(MotorcycleEntity.class, entity);
        assertEquals(689, motorcycleEntity.getDisplacementCc());
        assertEquals(motorcycle, mapper.toModel(entity));
    }
}
