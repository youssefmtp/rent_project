package com.bfb.rental.business.vehicules.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import java.time.LocalDate;
import java.util.UUID;

/** Véhicule louable. Les sous-types ({@link Car}, {@link Motorcycle}) sont créés par une VehicleFactory. */
@Getter
@ToString
@EqualsAndHashCode
@SuperBuilder(toBuilder = true)
public abstract sealed class Vehicle permits Car, Motorcycle {
    private final UUID id;
    private final String brand;
    private final String model;
    private final String motorization;
    private final String color;
    private final String registrationNumber;
    private final LocalDate dateAcquisition;
    private final VehicleStatus status;

    public abstract VehicleType getType();

    // Copies modifiées : Lombok ne génère pas toBuilder() sur une classe abstraite,
    // chaque sous-type l'implémente avec son propre builder.
    public abstract Vehicle withId(UUID id);

    public abstract Vehicle withRegistrationNumber(String registrationNumber);

    public abstract Vehicle withStatus(VehicleStatus status);
}
