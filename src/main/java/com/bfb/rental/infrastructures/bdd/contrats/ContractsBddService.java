package com.bfb.rental.infrastructures.bdd.contrats;

import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import com.bfb.rental.infrastructures.bdd.contrats.mapper.ContractEntityMapper;
import com.bfb.rental.infrastructures.bdd.contrats.repositories.ContractRepository;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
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
    private static final List<ContractStatus> BLOCKING_STATUSES =
            List.of(ContractStatus.EN_ATTENTE, ContractStatus.EN_COURS, ContractStatus.EN_RETARD);

    private final ContractRepository repository;
    private final ContractEntityMapper mapper;
    private final EntityManager entityManager;

    public Contract save(Contract contract) {
        // getReference : lie le contrat sans recharger le client ni le véhicule
        ClientEntity client = entityManager.getReference(ClientEntity.class, contract.getClientId());
        VehicleEntity vehicle = entityManager.getReference(VehicleEntity.class, contract.getVehicleId());
        return mapper.toModel(repository.save(mapper.toEntity(contract, client, vehicle)));
    }

    public Optional<Contract> findById(UUID id) {
        return repository.findById(id).map(mapper::toModel);
    }

    public List<Contract> findAll() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    public boolean isVehicleBooked(UUID vehicleId, LocalDate start, LocalDate end) {
        return repository.overlaps(vehicleId, start, end, BLOCKING_STATUSES);
    }

    public List<Contract> findPendingByVehicle(UUID vehicleId) {
        return repository.findByVehicleIdAndStatus(vehicleId, ContractStatus.EN_ATTENTE)
                .stream().map(mapper::toModel).toList();
    }

    public List<Contract> findOverdue(LocalDate date) {
        return repository.findByStatusAndDateEndBefore(ContractStatus.EN_COURS, date)
                .stream().map(mapper::toModel).toList();
    }

    public boolean hasLateContract(UUID clientId) {
        return repository.existsByClientIdAndStatus(clientId, ContractStatus.EN_RETARD);
    }

    public List<Contract> findInProgressByVehicle(UUID vehicleId) {
        return repository.findByVehicleIdAndStatus(vehicleId, ContractStatus.EN_COURS)
                .stream().map(mapper::toModel).toList();
    }

    public List<Contract> findPendingStartingUntil(LocalDate date) {
        return repository.findByStatusAndDateStartLessThanEqual(ContractStatus.EN_ATTENTE, date)
                .stream().map(mapper::toModel).toList();
    }

    public boolean hasLateContractForVehicle(UUID vehicleId) {
        return repository.existsByVehicleIdAndStatus(vehicleId, ContractStatus.EN_RETARD);
    }

    public boolean existsForClient(UUID clientId) {
        return repository.existsByClientId(clientId);
    }

    public boolean existsForVehicle(UUID vehicleId) {
        return repository.existsByVehicleId(vehicleId);
    }

    public void delete(UUID id) { repository.deleteById(id); }
}
