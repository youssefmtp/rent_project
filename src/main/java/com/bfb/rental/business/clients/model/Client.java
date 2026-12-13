package com.bfb.rental.business.clients.model;

import lombok.Builder;
import lombok.Value;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class Client {
    UUID id;
    String name;
    String firstName;
    LocalDate dateOfBirth;
    String licenseNumber;
    String adresse;
}

