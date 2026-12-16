package com.bfb.rental.business.vehicules;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import com.bfb.rental.infrastructures.events.vehicules.VehicleEventPublisher;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.Locale;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehiclesService {
    private final VehiclesBddService vehicles;
    private final VehicleEventPublisher publisher;
    private final ContractsBddService contracts;

    @Transactional
    public Vehicle create(Vehicle vehicle) {
        String registration = vehicle.getRegistrationNumber().strip().toUpperCase(Locale.ROOT);
        if (vehicles.registrationExists(registration)) {
            throw new BusinessRuleException("Cette immatriculation existe déjà");
        }
        return vehicles.save(vehicle
                .withId(null)
                .withRegistrationNumber(registration)
                .withStatus(VehicleStatus.DISPONIBLE));
    }

    @Transactional
    public Vehicle declareBreakdown(UUID id) {
        Vehicle vehicle = vehicles.findByIdWithLock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));
        Vehicle saved = vehicles.save(vehicle.withStatus(VehicleStatus.EN_PANNE));
        publisher.publishBreakdown(id);
        return saved;
    }

    public List<Vehicle> findAll() { return vehicles.findAll(); }

    public Vehicle findById(UUID id) {
        return vehicles.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));
    }

    @Transactional
    public Vehicle update(UUID id, Vehicle vehicle) {
        Vehicle current = findById(id);
        if (current.getType() != vehicle.getType()) {
            throw new BusinessRuleException("Le type d'un véhicule ne peut pas être modifié");
        }
        String registration = vehicle.getRegistrationNumber().strip().toUpperCase(Locale.ROOT);
        if (!registration.equals(current.getRegistrationNumber())
                && vehicles.registrationExists(registration)) {
            throw new BusinessRuleException("Cette immatriculation existe déjà");
        }
        return vehicles.save(vehicle
                .withId(id).withRegistrationNumber(registration).withStatus(current.getStatus()));
    }

    @Transactional
    public Vehicle repair(UUID id) {
        Vehicle vehicle = findById(id);
        if (vehicle.getStatus() != VehicleStatus.EN_PANNE) {
            throw new BusinessRuleException("Le véhicule n'est pas en panne");
        }
        VehicleStatus status = contracts.hasLateContractForVehicle(id)
                ? VehicleStatus.EN_LOCATION : VehicleStatus.DISPONIBLE;
        return vehicles.save(vehicle.withStatus(status));
    }

    @Transactional
    public void delete(UUID id) {
        findById(id);
        if (contracts.existsForVehicle(id)) {
            throw new BusinessRuleException("Ce véhicule a des contrats : suppression impossible");
        }
        vehicles.delete(id);
    }
}
