package com.bfb.rental.infrastructures.bdd.vehicules.entities;

import com.bfb.rental.business.vehicules.model.VehicleStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.time.LocalDate;
import java.util.UUID;

@Entity
@Table(name = "vehicles")
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "vehicle_type", discriminatorType = DiscriminatorType.STRING)
@Getter @Setter @NoArgsConstructor
public abstract class VehicleEntity {
    @Id @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;
    @Column(nullable = false)
    private String brand;
    @Column(nullable = false)
    private String model;
    @Column(nullable = false)
    private String motorization;
    @Column(nullable = false)
    private String color;
    @Column(nullable = false, unique = true)
    private String registrationNumber;
    @Column(nullable = false)
    private LocalDate dateAcquisition;
    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private VehicleStatus status;
}
