package com.bfb.rental.infrastructures.bdd.vehicules;

import com.bfb.rental.business.vehicules.model.Vehicle;
import com.bfb.rental.infrastructures.bdd.vehicules.mapper.VehicleEntityMapper;
import com.bfb.rental.infrastructures.bdd.vehicules.repositories.VehicleRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehiclesBddService {
    private final VehicleRepository repository;
    private final VehicleEntityMapper mapper;

    public Vehicle save(Vehicle vehicle) {
        return mapper.toModel(repository.save(mapper.toEntity(vehicle)));
    }

    public Optional<Vehicle> findById(UUID id) {
        return repository.findById(id).map(mapper::toModel);
    }

    /** À appeler dans une méthode @Transactional. */
    public Optional<Vehicle> findByIdWithLock(UUID id) {
        return repository.lockById(id).map(mapper::toModel);
    }

    public List<Vehicle> findAll() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    public boolean registrationExists(String registrationNumber) {
        return repository.existsByRegistrationNumberIgnoreCase(registrationNumber);
    }

    public void delete(UUID id) { repository.deleteById(id); }
}
