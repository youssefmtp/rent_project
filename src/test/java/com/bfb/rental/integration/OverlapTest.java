package com.bfb.rental.integration;

import com.bfb.rental.infrastructures.bdd.contrats.ContractsBddService;
import com.bfb.rental.business.clients.ClientsService;
import com.bfb.rental.business.clients.model.Client;
import com.bfb.rental.business.contrats.ContractsService;
import com.bfb.rental.business.contrats.model.Contract;
import com.bfb.rental.business.common.exceptions.BusinessRuleException;
import com.bfb.rental.business.vehicules.VehiclesService;
import com.bfb.rental.business.vehicules.model.Car;
import com.bfb.rental.business.vehicules.model.Vehicle;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import java.time.LocalDate;
import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:overlap",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class OverlapTest {
    @Autowired ClientsService clients;
    @Autowired VehiclesService vehicles;
    @Autowired ContractsService contracts;
    @Autowired ContractsBddService stored;

    @Test
    void checksOverlapAgainstTheDatabase() {
        Client client = clients.create(Client.builder().lastName("Martin").firstName("Paul")
                .birthDate(LocalDate.of(1985, 3, 2)).licenseNumber("XY987").adress("Lille").build());
        Vehicle vehicle = vehicles.create(Car.builder().brand("Peugeot").model("208")
                .motorization("Essence").color("Gris").registrationNumber("CC-456-DD")
                .dateAcquisition(LocalDate.of(2025, 1, 1)).doorCount(5).build());
        LocalDate start = LocalDate.now().plusDays(1);
        Contract first = Contract.builder().clientId(client.getId()).vehicleId(vehicle.getId())
                .dateStart(start).dateEnd(start.plusDays(3)).build();
        contracts.create(first);

        // un seul jour commun suffit à refuser
        Contract overlapping = first.toBuilder()
                .dateStart(start.plusDays(3)).dateEnd(start.plusDays(5)).build();
        assertThrows(BusinessRuleException.class, () -> contracts.create(overlapping));

        contracts.create(first.toBuilder()
                .dateStart(start.plusDays(4)).dateEnd(start.plusDays(5)).build());
        assertEquals(2, stored.findAll().stream()
                .filter(c -> c.getVehicleId().equals(vehicle.getId())).count());
    }
}
