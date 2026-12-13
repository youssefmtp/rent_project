package com.bfb.rental.infrastructures.bdd.vehicules.repositories;

import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehicleEntity;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.util.Optional;
import java.util.UUID;

public interface VehicleRepository extends JpaRepository<VehicleEntity, UUID> {
    boolean existsByRegistrationNumberIgnoreCase(String immatriculation);

    // Verrou : empêche deux réservations simultanées du même véhicule
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select v from VehicleEntity v where v.id = :id")
    Optional<VehicleEntity> lockById(@Param("id") UUID id);




}
