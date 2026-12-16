package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.model.VehicleStatus;
import com.bfb.rental.business.vehicules.model.VehicleType;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import java.time.LocalDate;
import java.util.UUID;

public record VehicleDto(UUID id, @NotBlank String brand, @NotBlank String model,
                         @NotBlank String engine, @NotBlank String color,
                         @NotBlank String registrationNumber, @NotNull LocalDate acquisitionDate,
                         VehicleStatus status, @NotNull VehicleType type,
                         @Positive Integer doorCount, @Positive Integer displacementCc) { }
