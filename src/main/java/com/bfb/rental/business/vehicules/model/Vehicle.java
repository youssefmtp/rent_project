package com.bfb.rental.business.vehicules.model;

import lombok.Builder;
import lombok.Value;
import java.time.LocalDate;
import java.util.UUID;

@Value
@Builder(toBuilder = true)
public class Vehicle {
    UUID id;
    String brand;
    String model;
    String motorization;
    String color;
    String registrationNumber;
    LocalDate dateAcquisition;
    VehicleStatus status;
}
