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
public final class Car extends Vehicle {
    private final int doorCount;

    @Override
    public VehicleType getType() { return VehicleType.CAR; }

    @Override
    public Car withId(UUID id) { return toBuilder().id(id).build(); }

    @Override
    public Car withRegistrationNumber(String registrationNumber) {
        return toBuilder().registrationNumber(registrationNumber).build();
    }

    @Override
    public Car withStatus(VehicleStatus status) { return toBuilder().status(status).build(); }
}
