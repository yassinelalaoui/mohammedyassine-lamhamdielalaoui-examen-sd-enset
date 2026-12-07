package ma.enset.beneficiaryservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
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
import java.util.Date;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class BeneficiaryControllerIntegrationTest {
    private static final String SECRET = "cG9jLWVuc2V0LWJhbmtpbmctZGV2LWp3dC1zZWNyZXQta2V5LTI1Ni1iaXRzLTIwMjY=";

    private static String token(String clientId) {
        return Jwts.builder().subject(clientId).claim("role", "CLIENT")
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET))).compact();
    }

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
                        .header("Authorization", "Bearer " + token("client-1"))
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
                .untilAsserted(() -> mockMvc.perform(get("/api/beneficiaries/{id}", id)
                                .header("Authorization", "Bearer " + token("client-1")))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.id").value(id))
                        .andExpect(jsonPath("$.nom").value("Bennani")));

        mockMvc.perform(get("/api/beneficiaries").header("Authorization", "Bearer " + token("client-1")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + id + "')]").exists());

        mockMvc.perform(get("/api/beneficiaries/{id}", id)
                        .header("Authorization", "Bearer " + token("client-2"))
                        .header("X-Client-Id", "client-1"))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/beneficiaries").header("Authorization", "Bearer " + token("client-2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + id + "')]").doesNotExist());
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
                        .header("Authorization", "Bearer " + token("client-1"))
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
                        .header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenBeneficiaryNotFound() throws Exception {
        mockMvc.perform(get("/api/beneficiaries/{id}", "non-existent-id")
                        .header("Authorization", "Bearer " + token("client-1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldRejectMissingAndInvalidToken() throws Exception {
        mockMvc.perform(get("/api/beneficiaries")).andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/beneficiaries").header("Authorization", "Bearer invalid"))
                .andExpect(status().isUnauthorized());
        String expired = Jwts.builder().subject("client-1").claim("role", "CLIENT")
                .expiration(new Date(System.currentTimeMillis() - 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET))).compact();
        mockMvc.perform(get("/api/beneficiaries").header("Authorization", "Bearer " + expired))
                .andExpect(status().isUnauthorized());
        mockMvc.perform(get("/api/beneficiaries").header("X-Client-Id", "client-1"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void shouldIgnoreSpoofedOwnerInBodyAndHeaders() throws Exception {
        MvcResult result = mockMvc.perform(post("/api/beneficiaries")
                        .header("Authorization", "Bearer " + token("client-1"))
                        .header("X-Client-Id", "client-2")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"nom\":\"Test\",\"prenom\":\"Client\",\"rib\":\"011780000012345678901234\",\"typePersonne\":\"PHYSIQUE\",\"clientId\":\"client-2\"}"))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.clientId").value("client-1"))
                .andReturn();
        String id = objectMapper.readTree(result.getResponse().getContentAsString()).get("id").asText();
        Awaitility.await().atMost(Duration.ofSeconds(5)).untilAsserted(() ->
                mockMvc.perform(get("/api/beneficiaries/{id}", id)
                                .header("Authorization", "Bearer " + token("client-2")))
                        .andExpect(status().isNotFound()));
    }
}
