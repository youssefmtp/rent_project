package com.bfb.rental.infrastructures.bdd.contrats;

import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import com.bfb.rental.infrastructures.bdd.contrats.mapper.ContratEntityMapper;
import com.bfb.rental.infrastructures.bdd.contrats.repositories.ContratRepository;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehiculeEntity;
import jakarta.persistence.EntityManager;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ContractsBddService {
    private static final List<ContractStatus> ETATS_BLOQUANTS =
            List.of(ContractStatus.EN_ATTENTE, ContractStatus.EN_COURS, ContractStatus.EN_RETARD);

    private final ContratRepository repository;
    private final ContratEntityMapper mapper;
    private final EntityManager entityManager;

    public Contract save(Contract contrat) {
        // getReference : lie le contrat sans recharger le client ni le véhicule
        ClientEntity client = entityManager.getReference(ClientEntity.class, contrat.getClientId());
        VehiculeEntity vehicule = entityManager.getReference(VehiculeEntity.class, contrat.getVehiculeId());
        return mapper.toModel(repository.save(mapper.versEntity(contrat, client, vehicule)));
    }

    public Optional<Contract> find(UUID id) {
        return repository.findById(id).map(mapper::toModel);
    }

    public List<Contract> lister() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    public boolean vehicleAlreadyReserved(UUID vehiculeId, LocalDate debut, LocalDate fin) {
        return repository.overlaps(vehiculeId, debut, fin, ETATS_BLOQUANTS);
    }

    public List<Contract> awaitingVehicle(UUID vehiculeId) {
        return repository.findByVehiculeIdAndStatus(vehiculeId, ContractStatus.EN_ATTENTE)
                .stream().map(mapper::toModel).toList();
    }

    public List<Contract> findOngoingContractsEndedBefore(LocalDate date) {
        return repository.findByStatusAndDateEndBefore(ContractStatus.EN_COURS, date)
                .stream().map(mapper::toModel).toList();
    }

    public boolean lateClient(UUID clientId) {
        return repository.existsByClientIdAndStatus(clientId, ContractStatus.EN_RETARD);
    }
}
