package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.model.Vehicle;
import org.springframework.stereotype.Component;

@Component
public class VehicleDtoMapper {
    public Vehicle toModel(VehicleDto d) {
        return Vehicle.builder().brand(d.brand()).model(d.model()).motorization(d.engine()).color(d.color())
                .registrationNumber(d.registrationNumber()).dateAcquisition(d.acquisitionDate()).build();
    }

    public VehicleDto toDto(Vehicle v) {
        return new VehicleDto(v.getId(), v.getBrand(), v.getModel(), v.getMotorization(), v.getColor(),
                v.getRegistrationNumber(), v.getDateAcquisition(), v.getStatus());
    }
}
