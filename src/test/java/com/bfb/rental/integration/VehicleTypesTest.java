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
        "spring.datasource.url=jdbc:h2:mem:vehicletypes",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class VehicleTypesTest {
    @Autowired WebApplicationContext context;
    private MockMvc mvc;

    private static final String CAR = """
            {"brand":"Renault","model":"Clio","engine":"Essence","color":"Bleu",
             "registrationNumber":"CAR-001","acquisitionDate":"2025-01-10",
             "type":"CAR","doorCount":5}""";
    private static final String MOTORCYCLE = """
            {"brand":"Yamaha","model":"MT-07","engine":"Essence","color":"Noir",
             "registrationNumber":"MOTO-001","acquisitionDate":"2025-03-01",
             "type":"MOTORCYCLE","displacementCc":689}""";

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

    private void expectStatus(String url, String json, int status) throws Exception {
        mvc.perform(post(url).contentType(MediaType.APPLICATION_JSON).content(json))
                .andExpect(status().is(status));
    }

    @Test
    void carAndMotorcycleAreStoredAndReadBackWithTheirOwnFields() throws Exception {
        String carId = create("/v1/vehicles", CAR);
        String motorcycleId = create("/v1/vehicles", MOTORCYCLE);

        mvc.perform(get("/v1/vehicles/" + carId))
                .andExpect(jsonPath("$.type").value("CAR"))
                .andExpect(jsonPath("$.doorCount").value(5))
                .andExpect(jsonPath("$.displacementCc").isEmpty())
                .andExpect(jsonPath("$.status").value("DISPONIBLE"));
        mvc.perform(get("/v1/vehicles/" + motorcycleId))
                .andExpect(jsonPath("$.type").value("MOTORCYCLE"))
                .andExpect(jsonPath("$.displacementCc").value(689))
                .andExpect(jsonPath("$.doorCount").isEmpty());
        mvc.perform(get("/v1/vehicles"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id=='" + carId + "')].type").value("CAR"))
                .andExpect(jsonPath("$[?(@.id=='" + motorcycleId + "')].type").value("MOTORCYCLE"));
    }

    @Test
    void requestsWithoutTheFieldOfTheirTypeAreRefused() throws Exception {
        expectStatus("/v1/vehicles", CAR.replace("\"registrationNumber\":\"CAR-001\"", "\"registrationNumber\":\"CAR-002\"")
                .replace(",\"doorCount\":5", ""), 409);
        expectStatus("/v1/vehicles", MOTORCYCLE.replace("\"registrationNumber\":\"MOTO-001\"", "\"registrationNumber\":\"MOTO-002\"")
                .replace(",\"displacementCc\":689", ""), 409);
    }

    @Test
    void missingOrUnknownTypeIsABadRequest() throws Exception {
        expectStatus("/v1/vehicles", CAR.replace("\"type\":\"CAR\",", "").replace("CAR-001", "CAR-003"), 400);
        expectStatus("/v1/vehicles", CAR.replace("\"CAR\"", "\"TRUCK\"").replace("CAR-001", "CAR-004"), 400);
    }

    @Test
    void theTypeOfAVehicleCannotBeChanged() throws Exception {
        String motorcycleId = create("/v1/vehicles", MOTORCYCLE.replace("MOTO-001", "MOTO-005"));
        mvc.perform(put("/v1/vehicles/" + motorcycleId).contentType(MediaType.APPLICATION_JSON)
                        .content(CAR.replace("CAR-001", "MOTO-005")))
                .andExpect(status().isConflict());
    }

    @Test
    void aMotorcycleCanBeRentedReturnedAndBrokenDown() throws Exception {
        String clientId = create("/v1/clients", """
                {"lastName":"Durand","firstName":"Alice","birthDate":"1990-05-01",
                 "licenseNumber":"MOTO-LIC-1","address":"1 rue de Lille"}""");
        String motorcycleId = create("/v1/vehicles", MOTORCYCLE.replace("MOTO-001", "MOTO-006"));
        LocalDate today = LocalDate.now();
        String contractId = create("/v1/contracts", """
                {"clientId":"%s","vehicleId":"%s","startDate":"%s","endDate":"%s"}"""
                .formatted(clientId, motorcycleId, today, today.plusDays(2)));

        mvc.perform(patch("/v1/contracts/" + contractId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"EN_COURS\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("EN_COURS"));
        mvc.perform(get("/v1/vehicles/" + motorcycleId))
                .andExpect(jsonPath("$.status").value("EN_LOCATION"))
                .andExpect(jsonPath("$.type").value("MOTORCYCLE"));

        mvc.perform(patch("/v1/contracts/" + contractId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"TERMINE\"}"))
                .andExpect(status().isOk());
        mvc.perform(get("/v1/vehicles/" + motorcycleId))
                .andExpect(jsonPath("$.status").value("DISPONIBLE"));

        mvc.perform(patch("/v1/vehicles/" + motorcycleId)
                        .contentType(MediaType.APPLICATION_JSON).content("{\"status\":\"EN_PANNE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.type").value("MOTORCYCLE"))
                .andExpect(jsonPath("$.status").value("EN_PANNE"));
    }
}
