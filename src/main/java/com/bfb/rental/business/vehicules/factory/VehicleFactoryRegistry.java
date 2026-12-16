package com.bfb.rental.business.vehicules.factory;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleType;
import org.springframework.stereotype.Component;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/**
 * Choisit la factory du bon type. Ajouter un type de véhicule = une classe modèle + une VehicleFactory,
 * sans modifier ce registre (Spring injecte toutes les factories disponibles).
 */
@Component
public class VehicleFactoryRegistry {
    private final Map<VehicleType, VehicleFactory> factories = new EnumMap<>(VehicleType.class);

    public VehicleFactoryRegistry(List<VehicleFactory> available) {
        for (VehicleFactory factory : available) {
            if (factories.putIfAbsent(factory.type(), factory) != null) {
                throw new IllegalStateException("Deux factories pour le type " + factory.type());
            }
        }
    }

    public Vehicle create(VehicleSpec spec) {
        VehicleFactory factory = factories.get(spec.type());
        if (factory == null) {
            throw new BusinessRuleException("Type de véhicule non géré : " + spec.type());
        }
        return factory.create(spec);
    }
}
