package com.bfb.rental.interfaces.rest.contrats;

import com.bfb.rental.business.contrats.model.Contract;
import org.springframework.stereotype.Component;

@Component
public class ContractDtoMapper {
    public Contract toModel(ContractDto d) {
        return Contract.builder().clientId(d.clientId()).vehicleId(d.vehicleId())
                .dateStart(d.startDate()).dateEnd(d.endDate()).build();
    }

    public ContractDto toDto(Contract c) {
        return new ContractDto(c.getId(), c.getClientId(), c.getVehicleId(), c.getDateStart(),
                c.getDateEnd(), c.getDateEffectiveReturn(), c.getStatus());
    }
}
