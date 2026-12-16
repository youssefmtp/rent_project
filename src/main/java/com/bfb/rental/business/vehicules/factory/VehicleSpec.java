package com.bfb.rental.business.vehicules.factory;

import com.bfb.rental.business.vehicules.model.VehicleType;
import java.time.LocalDate;

/** Données de création d'un véhicule, neutres vis-à-vis du type. Les champs propres à un type peuvent être nuls. */
public record VehicleSpec(VehicleType type, String brand, String model, String motorization,
                          String color, String registrationNumber, LocalDate dateAcquisition,
                          Integer doorCount, Integer displacementCc) { }
