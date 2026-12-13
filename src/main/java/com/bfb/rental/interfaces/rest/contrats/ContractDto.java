package com.bfb.rental.interfaces.rest.contrats;

import com.bfb.rental.business.contrats.model.ContractStatus;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record ContractDto(UUID id, @NotNull UUID clientId, @NotNull UUID vehicleId,
                          @NotNull LocalDate startDate, @NotNull LocalDate endDate,
                          LocalDate actualReturnDate, ContractStatus status) { }
