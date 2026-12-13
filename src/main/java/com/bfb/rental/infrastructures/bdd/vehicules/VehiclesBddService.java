package com.bfb.rental.infrastructures.bdd.vehicules;

import com.bfb.rental.business.vehicules.model.Vehicule;
import com.bfb.rental.infrastructures.bdd.vehicules.mapper.VehiculeEntityMapper;
import com.bfb.rental.infrastructures.bdd.vehicules.repositories.VehiculeRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class VehiculesBddService {
    private final VehiculeRepository repository;
    private final VehiculeEntityMapper mapper;

    public Vehicule save(Vehicule vehicule) {
        return mapper.toModel(repository.save(mapper.versEntity(vehicule)));
    }

    public Optional<Vehicule> find(UUID id) {
        return repository.findById(id).map(mapper::toModel);
    }

    /** À appeler dans une méthode @Transactional. */
    public Optional<Vehicule> findWithLock(UUID id) {
        return repository.lock(id).map(mapper::toModel);
    }

    public List<Vehicule> lister() {
        return repository.findAll().stream().map(mapper::toModel).toList();
    }

    public boolean registrationExist(String immatriculation) {
        return repository.existsByRegistrationIgnoreCase(immatriculation);
    }
}
