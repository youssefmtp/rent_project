package com.bfb.rental.business.vehicules.factory;

import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleType;

/** Factory Method : chaque implémentation décide quelle classe concrète instancier pour son type. */
public interface VehicleFactory {
    VehicleType type();

    Vehicle create(VehicleSpec spec);
}
