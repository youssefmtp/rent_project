package com.bfb.rental.business.contrats;

import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.common.exceptions.ResourceNotFoundException;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.infrastructures.bdd.clients.ClientsBddService;
import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.infrastructures.bdd.vehicules.VehiclesBddService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Clock;
import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional
public class ContractsService {
    private final ContractsBddService contracts;
    private final ClientsBddService clients;
    private final VehiclesBddService vehicles;
    private final ContractsServiceValidator validator;
    private final Clock clock;

    public Contract create(Contract contract) {
        clients.findById(contract.getClientId())
                .orElseThrow(() -> new ResourceNotFoundException("Client introuvable"));
        lockVehicle(contract.getVehicleId());
        validator.validate(contract);
        return contracts.save(contract.toBuilder()
                .id(null).dateEffectiveReturn(null).status(ContractStatus.EN_ATTENTE).build());
    }

    public Contract start(UUID id) {
        Contract contract = find(id);
        Vehicle vehicle = lockVehicle(contract.getVehicleId());
        LocalDate today = LocalDate.now(clock);
        if (vehicle.getStatus() != VehicleStatus.DISPONIBLE
                || today.isBefore(contract.getDateStart()) || today.isAfter(contract.getDateEnd())) {
            throw new BusinessRuleException("Le contrat ne peut pas démarrer");
        }
        Contract started = change(contract, ContractStatus.EN_COURS);
        vehicles.save(vehicle.toBuilder().status(VehicleStatus.EN_LOCATION).build());
        return started;
    }

    public Contract returnVehicle(UUID id) {
        Contract contract = find(id);
        Vehicle vehicle = lockVehicle(contract.getVehicleId());
        Contract finished = change(contract.toBuilder()
                .dateEffectiveReturn(LocalDate.now(clock)).build(), ContractStatus.TERMINE);
        if (vehicle.getStatus() == VehicleStatus.EN_LOCATION) {
            vehicles.save(vehicle.toBuilder().status(VehicleStatus.DISPONIBLE).build());
        }
        return finished;
    }

    public Contract cancel(UUID id) {
        return change(find(id), ContractStatus.ANNULE);
    }

    public void handleBreakdown(UUID vehicleId) {
        contracts.findPendingByVehicle(vehicleId)
                .forEach(c -> change(c, ContractStatus.ANNULE));
        contracts.findInProgressByVehicle(vehicleId)
                .forEach(c -> change(c, ContractStatus.TERMINE));
    }

    public void processLateContracts() {
        LocalDate today = LocalDate.now(clock);
        // 1. les contrats échus passent en retard
        contracts.findOverdue(today).forEach(c -> change(c, ContractStatus.EN_RETARD));
        // 2. les contrats suivants qui ne peuvent pas démarrer sont annulés
        contracts.findPendingStartingUntil(today).stream()
                .filter(c -> contracts.hasLateContractForVehicle(c.getVehicleId()))
                .forEach(c -> change(c, ContractStatus.ANNULE));
    }

    @Transactional(readOnly = true)
    public List<Contract> findAll() { return contracts.findAll(); }

    private Contract find(UUID id) {
        return contracts.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Contrat introuvable"));
    }

    private Vehicle lockVehicle(UUID id) {
        return vehicles.findByIdWithLock(id)
                .orElseThrow(() -> new ResourceNotFoundException("Véhicule introuvable"));
    }

    private Contract change(Contract contract, ContractStatus target) {
        if (!contract.getStatus().canTransitionTo(target)) {
            throw new BusinessRuleException(
                    "Transition interdite : " + contract.getStatus() + " vers " + target);
        }
        return contracts.save(contract.toBuilder().status(target).build());
    }

    @Transactional(readOnly = true)
    public Contract findById(UUID id) { return find(id); }

    public void delete(UUID id) {
        if (find(id).getStatus() != ContractStatus.ANNULE) {
            throw new BusinessRuleException("Seul un contrat annulé peut être supprimé");
        }
        contracts.delete(id);
    }
}
