package com.bfb.rental.infrastructures.bdd.vehicules.mapper;

import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
import org.springframework.stereotype.Component;

@Component
public class VehicleEntityMapper {
    public VehicleEntity toEntity(Vehicle v) {
        VehicleEntity e = new VehicleEntity();
        e.setId(v.getId());
        e.setBrand(v.getBrand());
        e.setModel(v.getModel());
        e.setMotorization(v.getMotorization());
        e.setColor(v.getColor());
        e.setRegistrationNumber(v.getRegistrationNumber());
        e.setDateAcquisition(v.getDateAcquisition());
        e.setStatus(v.getStatus());
        return e;
    }

    public Vehicle toModel(VehicleEntity e) {
        return Vehicle.builder()
                .id(e.getId())
                .brand(e.getBrand())
                .model(e.getModel())
                .motorization(e.getMotorization())
                .color(e.getColor())
                .registrationNumber(e.getRegistrationNumber())
                .dateAcquisition(e.getDateAcquisition())
                .status(e.getStatus())
                .build();
    }
}
