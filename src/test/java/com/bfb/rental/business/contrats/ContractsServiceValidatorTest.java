package com.bfb.rental.business.contrats;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.model.ValidatorResult;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.validators.ContractValidator;
import org.junit.jupiter.api.Test;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContractsServiceValidatorTest {
    private final Contract contract = Contract.builder().build();

    private ContractsServiceValidator with(ValidatorResult result) {
        ContractValidator v = mock(ContractValidator.class);
        when(v.validate(any())).thenReturn(result);
        return new ContractsServiceValidator(List.of(v));
    }

}
