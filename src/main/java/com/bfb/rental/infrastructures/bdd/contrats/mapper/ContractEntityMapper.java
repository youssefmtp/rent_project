package com.bfb.rental.infrastructures.bdd.contrats.mapper;

import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import com.bfb.rental.infrastructures.bdd.contrats.entities.ContratEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehiculeEntity;
import org.springframework.stereotype.Component;

@Component
public class ContratEntityMapper {
    public ContratEntity versEntity(Contract c, ClientEntity client, VehiculeEntity vehicule) {
        ContratEntity e = new ContratEntity();
        e.setId(c.getId());
        e.setClient(client);
        e.setVehicule(vehicule);
        e.setDateStart(c.getDateStart());
        e.setDateEnd(c.getDateEnd());
        e.setDateEffectiveReturn(c.getDateEffectiveReturn());
        e.setStatus(c.getStatus());
        return e;
    }

    public Contract toModel(ContratEntity e) {
        return Contract.builder()
                .id(e.getId())
                .clientId(e.getClient().getId())
                .vehicleId(e.getVehicule().getId())
                .dateStart(e.getDateStart())
                .dateEnd(e.getDateEnd())
                .dateEffectiveReturn(e.getDateEffectiveReturn())
                .status(e.getStatus())
                .build();
    }
}
