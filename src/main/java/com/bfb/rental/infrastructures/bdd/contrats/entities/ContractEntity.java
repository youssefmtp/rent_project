package com.bfb.rental.infrastructures.bdd.contrats.entities;

import com.bfb.rental.business.contrats.model.ContractStatus;
import com.bfb.rental.infrastructures.bdd.clients.entities.ClientEntity;
import com.bfb.rental.infrastructures.bdd.vehicules.entities.VehiculeEntity;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "contrat")
@Getter @Setter @NoArgsConstructor
public class ContractEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private ClientEntity client;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    private VehiculeEntity vehicule;
    @Column(nullable = false)
    private LocalDate dateStart;
    @Column(nullable = false)
    private LocalDate dateEnd;
    private LocalDate dateEffectiveReturn;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private ContractStatus status;
}
