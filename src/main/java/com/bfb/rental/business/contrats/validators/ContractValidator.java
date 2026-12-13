package com.bfb.rental.business.contrats.validators;

import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.business.contrats.model.Contract;

public interface ContractValidator {
    ValidatorResult validate(Contract contract);
}
