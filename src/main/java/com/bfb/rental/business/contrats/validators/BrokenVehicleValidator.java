package com.bfb.rental.business.contrats.validators;

import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class BrokenVehicleValidator implements ContractValidator {
    private final VehiclesBddService vehicles;

    public ValidatorResult validate(Contract contract) {
        return vehicles.findById(contract.getVehicleId())
                .map(v -> v.getStatus() == VehicleStatus.EN_PANNE).orElse(false)
                ? ValidatorResult.error("Le véhicule est en panne")
                : ValidatorResult.ok();
    }
}
