package com.bfb.rental.interfaces.rest.clients;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Past;
import java.time.LocalDate;
import java.util.UUID;

public record ClientDto(UUID id, @NotBlank String lastName, @NotBlank String firstName,
                        @NotNull @Past LocalDate birthDate, @NotBlank String licenseNumber,
                        @NotBlank String address) { }
