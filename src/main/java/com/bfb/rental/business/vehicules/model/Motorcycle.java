package com.bfb.rental.business.vehicules.model;

import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.ToString;
import lombok.experimental.SuperBuilder;
import java.util.UUID;

@Getter
@ToString(callSuper = true)
@EqualsAndHashCode(callSuper = true)
@SuperBuilder(toBuilder = true)
public final class Motorcycle extends Vehicle {
    /** Cylindrée en cm3. */
    private final int displacementCc;

    @Override
    public VehicleType getType() { return VehicleType.MOTORCYCLE; }

    @Override
    public Motorcycle withId(UUID id) { return toBuilder().id(id).build(); }

    @Override
    public Motorcycle withRegistrationNumber(String registrationNumber) {
        return toBuilder().registrationNumber(registrationNumber).build();
    }

    @Override
    public Motorcycle withStatus(VehicleStatus status) { return toBuilder().status(status).build(); }
}
