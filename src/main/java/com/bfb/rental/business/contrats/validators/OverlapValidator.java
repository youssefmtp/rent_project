package com.bfb.rental.business.contrats.validators;

import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class OverlapValidator implements ContractValidator {
    private final ContractsBddService contracts;

    public ValidatorResult validate(Contract contract) {
        return contracts.isVehicleBooked(contract.getVehicleId(), contract.getDateStart(), contract.getDateEnd())
                ? ValidatorResult.error("Le véhicule est déjà réservé sur cette période")
                : ValidatorResult.ok();
    }
}
