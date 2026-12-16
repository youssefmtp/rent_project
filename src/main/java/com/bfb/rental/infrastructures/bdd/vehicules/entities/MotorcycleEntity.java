package com.bfb.rental.infrastructures.bdd.vehicules.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("MOTORCYCLE")
@Getter @Setter @NoArgsConstructor
public class MotorcycleEntity extends VehicleEntity {
    private Integer displacementCc;
}
