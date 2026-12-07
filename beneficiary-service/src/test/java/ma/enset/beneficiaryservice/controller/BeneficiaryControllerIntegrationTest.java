package ma.enset.beneficiaryservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import ma.enset.beneficiaryservice.dto.CreateBeneficiaryRequest;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.time.Duration;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BeneficiaryControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldCreateAndQueryBeneficiaryEndToEnd() throws Exception {
        CreateBeneficiaryRequest request = new CreateBeneficiaryRequest(
                "Bennani",
                "Sara",
                "011 780 0000123456789012 34",
                BeneficiaryType.PHYSIQUE
        );

        MvcResult result = mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.nom").value("Bennani"))
                .andExpect(jsonPath("$.prenom").value("Sara"))
                .andExpect(jsonPath("$.rib").value("011780000012345678901234"))
                .andExpect(jsonPath("$.typePersonne").value("PHYSIQUE"))
                .andReturn();

        JsonNode createdJson = objectMapper.readTree(result.getResponse().getContentAsString());
        String id = createdJson.get("id").asText();

        // Cohérence éventuelle : attendre que la projection JPA soit alimentée par l'événement Axon
        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> mockMvc.perform(get("/api/beneficiaries/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(id))
                        .andExpect(jsonPath("$.nom").value("Bennani")));

        mockMvc.perform(get("/api/beneficiaries"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + id + "')]").exists());
    }

    @Test
    void shouldReturn400WhenRibIsInvalid() throws Exception {
        CreateBeneficiaryRequest request = new CreateBeneficiaryRequest(
                "Bennani",
                "Sara",
                "000780000012345678901234",
                BeneficiaryType.PHYSIQUE
        );

        mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn400WhenPhysiqueBeneficiaryHasNoPrenom() throws Exception {
        CreateBeneficiaryRequest request = new CreateBeneficiaryRequest(
                "Bennani",
                "",
                "011780000012345678901234",
                BeneficiaryType.PHYSIQUE
        );

        mockMvc.perform(post("/api/beneficiaries")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenBeneficiaryNotFound() throws Exception {
        mockMvc.perform(get("/api/beneficiaries/{id}", "non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
