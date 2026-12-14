package com.bfb.rental.business.contrats;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import org.junit.jupiter.api.Test;
import java.time.Clock;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class ContractDeletionTest {
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final ContractsService service = new ContractsService(contracts,
            mock(ClientsBddService.class), mock(VehiclesBddService.class),
            mock(ContractsServiceValidator.class), Clock.systemUTC());

    @Test
    void refusesToDeleteActiveContract() {
        UUID id = UUID.randomUUID();
        when(contracts.findById(id)).thenReturn(Optional.of(
                Contract.builder().id(id).status(ContractStatus.EN_COURS).build()));
        assertThrows(BusinessRuleException.class, () -> service.delete(id));
        verify(contracts, never()).delete(id);
    }
}
