package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.factory.VehicleFactoryRegistry;
import com.bfb.rental.business.vehicules.factory.VehicleSpec;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class VehicleDtoMapper {
    private final VehicleFactoryRegistry factories;

    /** Le type de véhicule est instancié par la factory correspondante. */
    public Vehicle toModel(VehicleDto d) {
        return factories.create(new VehicleSpec(d.type(), d.brand(), d.model(), d.engine(), d.color(),
                d.registrationNumber(), d.acquisitionDate(), d.doorCount(), d.displacementCc()));
    }

    public VehicleDto toDto(Vehicle v) {
        Integer doorCount = v instanceof Car c ? c.getDoorCount() : null;
        Integer displacementCc = v instanceof Motorcycle m ? m.getDisplacementCc() : null;
        return new VehicleDto(v.getId(), v.getBrand(), v.getModel(), v.getMotorization(), v.getColor(),
                v.getRegistrationNumber(), v.getDateAcquisition(), v.getStatus(), v.getType(),
                doorCount, displacementCc);
    }
}
