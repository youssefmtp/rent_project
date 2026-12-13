package com.bfb.rental.infrastructures.bdd.vehicules.mapper;

import com.bfb.rental.business.vehicules.model.Vehicule;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehiculeEntity;
import org.springframework.stereotype.Component;

@Component
public class VehiculeEntityMapper {
    public VehiculeEntity versEntity(Vehicule v) {
        VehiculeEntity e = new VehiculeEntity();
        e.setId(v.getId());
        e.setBrand(v.getBrand());
        e.setModel(v.getModel());
        e.setMotorization(v.getMotorization());
        e.setColor(v.getColor());
        e.setRegistration(v.getRegistration());
        e.setDateAcquisition(v.getDateAcquisition());
        e.setStatus(v.getStatus());
        return e;
    }

    public Vehicule toModel(VehiculeEntity e) {
        return Vehicule.builder()
                .id(e.getId())
                .brand(e.getBrand())
                .model(e.getModel())
                .motorization(e.getMotorization())
                .color(e.getColor())
                .registration(e.getRegistration())
                .dateAcquisition(e.getDateAcquisition())
                .status(e.getStatus())
                .build();
    }
}
