package com.bfb.rental.business.contrats;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.validators.ContractValidator;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;
import java.util.List;

@Component
@RequiredArgsConstructor
public class ContractsServiceValidator {
    private final List<ContractValidator> validators;

    public void validate(Contract contract) {
        List<String> errors = validators.stream()
                .flatMap(v -> v.validate(contract).errors().stream()).toList();
        if (!errors.isEmpty()) throw new BusinessRuleException(errors);
    }
}
