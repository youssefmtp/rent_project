package com.bfb.rental.interfaces.rest.contrats;

import com.bfb.rental.business.contrats.model.ContractStatus;
import jakarta.validation.constraints.NotNull;

public record ContractStatusDto(@NotNull ContractStatus status) { }
