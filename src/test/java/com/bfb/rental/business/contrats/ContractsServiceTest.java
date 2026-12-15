package com.bfb.rental.business.contrats;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import org.junit.jupiter.api.Test;
import java.time.*;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.argThat;
import static org.mockito.Mockito.*;

class ContractsServiceTest {
    private final ContractsBddService contracts = mock(ContractsBddService.class);
    private final Clock clock = Clock.fixed(Instant.parse("2026-12-13T12:00:00Z"), ZoneOffset.UTC);
    private final ContractsService service = new ContractsService(contracts,
            mock(ClientsBddService.class), mock(VehiclesBddService.class),
            mock(ContractsServiceValidator.class), clock);

    private Contract contract(ContractStatus status) {
        return Contract.builder().id(UUID.randomUUID()).vehicleId(UUID.randomUUID()).status(status).build();
    }

    @Test
    void marksOverdueContractAsLate() {
        when(contracts.findOverdue(LocalDate.now(clock)))
                .thenReturn(List.of(contract(ContractStatus.EN_COURS)));
        service.processLateContracts();
        verify(contracts).save(argThat(c -> c.getStatus() == ContractStatus.EN_RETARD));
    }

    @Test
    void cancelsBlockedNextContract() {
        Contract next = contract(ContractStatus.EN_ATTENTE);
        when(contracts.findPendingStartingUntil(LocalDate.now(clock))).thenReturn(List.of(next));
        when(contracts.hasLateContractForVehicle(next.getVehicleId())).thenReturn(true);
        service.processLateContracts();
        verify(contracts).save(argThat(c -> c.getStatus() == ContractStatus.ANNULE));
    }

}
