package com.bfb.rental.business.vehicules.factory;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.model.Motorcycle;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleType;
import org.springframework.stereotype.Component;

@Component
public class MotorcycleFactory implements VehicleFactory {
    @Override
    public VehicleType type() { return VehicleType.MOTORCYCLE; }

    @Override
    public Vehicle create(VehicleSpec spec) {
        if (spec.displacementCc() == null || spec.displacementCc() <= 0) {
            throw new BusinessRuleException("La cylindrée est obligatoire pour une moto");
        }
        return Motorcycle.builder()
                .brand(spec.brand()).model(spec.model()).motorization(spec.motorization())
                .color(spec.color()).registrationNumber(spec.registrationNumber())
                .dateAcquisition(spec.dateAcquisition())
                .displacementCc(spec.displacementCc())
                .build();
    }
}
