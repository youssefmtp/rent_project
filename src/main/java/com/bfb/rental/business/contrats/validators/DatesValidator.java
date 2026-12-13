package com.bfb.rental.business.contrats.validators;

import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.business.contrats.model.Contract;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.time.Clock;
import java.time.LocalDate;

@Component
@RequiredArgsConstructor
public class DatesValidator implements ContractValidator {
    private final Clock clock;

    public ValidatorResult validate(Contract contract) {
        boolean invalid = contract.getDateStart().isBefore(LocalDate.now(clock))
                || contract.getDateEnd().isBefore(contract.getDateStart());
        return invalid ? ValidatorResult.error("Dates du contrat invalides") : ValidatorResult.ok();
    }
}
