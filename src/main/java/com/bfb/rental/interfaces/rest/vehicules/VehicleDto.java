package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.model.VehicleStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.UUID;

public record VehicleDto(UUID id, @NotBlank String brand, @NotBlank String model,
                         @NotBlank String engine, @NotBlank String color,
                         @NotBlank String registrationNumber, @NotNull LocalDate acquisitionDate,
                         VehicleStatus status) { }
