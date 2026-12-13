package com.bfb.rental.interfaces.rest.vehicules;

import com.bfb.rental.business.vehicules.model.VehicleStatus;
import jakarta.validation.constraints.NotNull;

public record VehicleStatusDto(@NotNull VehicleStatus status) { }
