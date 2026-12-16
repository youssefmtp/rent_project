package com.bfb.rental.integration;

import com.jayway.jsonpath.JsonPath;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.web.context.WebApplicationContext;
import java.time.LocalDate;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:test",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class RentalFlowTest {
    @Autowired WebApplicationContext context;
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        mvc = MockMvcBuilders.webAppContextSetup(context).build();
    }

    private String create(String url, String json) throws Exception {
        String body = mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        return JsonPath.read(body, "$.id");
    }

    @Test
    void breakdownCancelsReservation() throws Exception {
        String clientId = create("/v1/clients", """
                {"lastName":"Durand","firstName":"Alice","birthDate":"1990-05-01",
                 "licenseNumber":"AB123","address":"1 rue de Lille"}""");
        String vehicleId = create("/v1/vehicles", """
                {"brand":"Renault","model":"Clio","engine":"Essence","color":"Bleu",
                 "registrationNumber":"AA-123-BB","acquisitionDate":"2025-01-10",
                 "type":"CAR","doorCount":5}""");
        LocalDate start = LocalDate.now().plusDays(1);
        String contract = """
                {"clientId":"%s","vehicleId":"%s","startDate":"%s","endDate":"%s"}"""
                .formatted(clientId, vehicleId, start, start.plusDays(3));
        String contractId = create("/v1/contracts", contract);

        // double réservation refusée
        mvc.perform(post("/v1/contracts").contentType(MediaType.APPLICATION_JSON).content(contract))
                .andExpect(status().isConflict());

        mvc.perform(patch("/v1/vehicles/" + vehicleId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"EN_PANNE\"}"))
                .andExpect(status().isOk());

        mvc.perform(get("/v1/contracts/" + contractId))
                .andExpect(jsonPath("$.status").value("ANNULE"));
    }
}
