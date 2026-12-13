package com.bfb.rental.infrastructures.bdd.contrats.repositories;

import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.infrastructures.bdd.contrats.entities.ContratEntity;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import java.time.LocalDate;
import java.util.Collection;
import java.util.List;
import java.util.UUID;

public interface ContractRepository extends JpaRepository<ContratEntity, UUID> {
    @Query("""
            select count(c) > 0 from ContractEntity c
            where c.vehicule.id = :vehiculeId and c.status in :etats
              and c.dateStart <= :fin and c.dateEnd >= :debut
            """)
    boolean overlaps(@Param("vehiculeId") UUID vehiculeId,
                      @Param("start") LocalDate start,
                      @Param("end") LocalDate end,
                      @Param("status") Collection<ContractStatus> status);

    List<ContratEntity> findByVehiculeIdAndStatus(UUID vehiculeId, ContractStatus status);

    List<ContratEntity> findByStatusAndDateEndBefore(ContractStatus status, LocalDate date);

    boolean existsByClientIdAndStatus(UUID clientId, ContractStatus status);
}
