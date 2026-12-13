package com.bfb.rental.infrastructures.bdd.clients.repositories;

import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import java.time.LocalDate;
import java.util.UUID;

public interface ClientRepository extends JpaRepository<ClientEntity, UUID> {
    boolean existsByLastNameIgnoreCaseAndFirstNameIgnoreCaseAndBirthDate(
            String name, String firstName, LocalDate dateOfBirth);

    boolean existsByLicenseNumber(String licenseNumber);
}
