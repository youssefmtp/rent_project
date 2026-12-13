package com.bfb.rental.business.contrats.model;

import lombok.Builder;
import lombok.Value;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class Contract {
    UUID id;
    UUID clientId;
    UUID vehicleId;
    LocalDate dateStart;
    LocalDate dateEnd;
    LocalDate dateEffectiveReturn;
    ContractStatus status;
}
