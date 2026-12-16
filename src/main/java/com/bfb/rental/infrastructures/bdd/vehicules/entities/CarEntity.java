package com.bfb.rental.infrastructures.bdd.vehicules.entities;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("CAR")
@Getter @Setter @NoArgsConstructor
public class CarEntity extends VehicleEntity {
    private Integer doorCount;
}
