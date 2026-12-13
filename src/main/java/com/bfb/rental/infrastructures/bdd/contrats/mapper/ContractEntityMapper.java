package com.bfb.rental.infrastructures.bdd.contrats.mapper;

import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import com.bfb.rental.infrastructures.bdd.contrats.entities.ContractEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
import org.springframework.stereotype.Component;

@Component
public class ContractEntityMapper {
    public ContractEntity toEntity(Contract c, ClientEntity client, VehicleEntity vehicle) {
        ContractEntity e = new ContractEntity();
        e.setId(c.getId());
        e.setClient(client);
        e.setVehicle(vehicle);
        e.setDateStart(c.getDateStart());
        e.setDateEnd(c.getDateEnd());
        e.setDateEffectiveReturn(c.getDateEffectiveReturn());
        e.setStatus(c.getStatus());
        return e;
    }

    public Contract toModel(ContractEntity e) {
        return Contract.builder()
                .id(e.getId())
                .clientId(e.getClient().getId())
                .vehicleId(e.getVehicle().getId())
                .dateStart(e.getDateStart())
                .dateEnd(e.getDateEnd())
                .dateEffectiveReturn(e.getDateEffectiveReturn())
                .status(e.getStatus())
                .build();
    }
}
