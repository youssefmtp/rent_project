package com.bfb.rental.infrastructures.bdd.contrats.repositories;

import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.infrastructures.bdd.contrats.entities.ContractEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<ContractEntity, UUID> {
    @Query("""
            select count(c) > 0 from ContractEntity c
            where c.vehicle.id = :vehicleId and c.status in :status
              and c.dateStart <= :end and c.dateEnd >= :start
            """)
    boolean overlaps(@Param("vehicleId") UUID vehicleId,
                      @Param("start") LocalDate dateStart,
                      @Param("end") LocalDate dateEnd,
                      @Param("status") Collection<ContractStatus> status);

    List<ContractEntity> findByVehicleIdAndStatus(UUID vehicleId, ContractStatus status);

    List<ContractEntity> findByStatusAndDateEndBefore(ContractStatus status, LocalDate date);

    boolean existsByClientIdAndStatus(UUID clientId, ContractStatus status);

    List<ContractEntity> findByStatusAndDateStartLessThanEqual(ContractStatus status, LocalDate date);

    boolean existsByVehicleIdAndStatus(UUID vehicleId, ContractStatus status);

    boolean existsByClientId(UUID clientId);

    boolean existsByVehicleId(UUID vehicleId);
}
