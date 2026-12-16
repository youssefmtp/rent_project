package com.bfb.rental.infrastructures.bdd.vehicules.mapper;

import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.CarEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.MotorcycleEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
import org.hibernate.Hibernate;
import org.springframework.stereotype.Component;

@Component
public class VehicleEntityMapper {
    public VehicleEntity toEntity(Vehicle v) {
        VehicleEntity e = switch (v) {
            case Car c -> {
                CarEntity car = new CarEntity();
                car.setDoorCount(c.getDoorCount());
                yield car;
            }
            case Motorcycle m -> {
                MotorcycleEntity motorcycle = new MotorcycleEntity();
                motorcycle.setDisplacementCc(m.getDisplacementCc());
                yield motorcycle;
            }
        };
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

    public Vehicle toModel(VehicleEntity loaded) {
        // Le contrat référence son véhicule en LAZY : on peut recevoir un proxy de la classe abstraite.
        VehicleEntity e = (VehicleEntity) Hibernate.unproxy(loaded);
        return switch (e) {
            case CarEntity c -> Car.builder()
                    .id(c.getId()).brand(c.getBrand()).model(c.getModel())
                    .motorization(c.getMotorization()).color(c.getColor())
                    .registrationNumber(c.getRegistrationNumber())
                    .dateAcquisition(c.getDateAcquisition()).status(c.getStatus())
                    .doorCount(c.getDoorCount())
                    .build();
            case MotorcycleEntity m -> Motorcycle.builder()
                    .id(m.getId()).brand(m.getBrand()).model(m.getModel())
                    .motorization(m.getMotorization()).color(m.getColor())
                    .registrationNumber(m.getRegistrationNumber())
                    .dateAcquisition(m.getDateAcquisition()).status(m.getStatus())
                    .displacementCc(m.getDisplacementCc())
                    .build();
            default -> throw new IllegalStateException("Type de véhicule inconnu : " + e.getClass().getName());
        };
    }
}
