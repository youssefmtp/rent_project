package com.bfb.rental.business.contrats.model;

import lombok.Builder;
import lombok.Value;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class Contrat {
    UUID id;
    UUID clientId;
    UUID vehiculeId;
    LocalDate dateStart;
    LocalDate dateEnd;
    LocalDate dateEffectiveReturn;
    ContractStatus status;
}
