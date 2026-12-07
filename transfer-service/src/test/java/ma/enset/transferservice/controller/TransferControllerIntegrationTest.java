package ma.enset.transferservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import ma.enset.transferservice.domain.TransferType;
import ma.enset.transferservice.dto.CreateTransferRequest;
import ma.enset.transferservice.infrastructure.BeneficiaryClient;
import org.awaitility.Awaitility;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.math.BigDecimal;
import java.time.Duration;
import java.util.Date;

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferControllerIntegrationTest {
    private static final String SECRET = "cG9jLWVuc2V0LWJhbmtpbmctZGV2LWp3dC1zZWNyZXQta2V5LTI1Ni1iaXRzLTIwMjY=";
    private static String token(String clientId) {
        return token(clientId, "CLIENT");
    }
    private static String token(String clientId, String role) {
        return Jwts.builder().subject(clientId).claim("role", role)
                .expiration(new Date(System.currentTimeMillis() + 60_000))
                .signWith(Keys.hmacShaKeyFor(Decoders.BASE64.decode(SECRET))).compact();
    }

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BeneficiaryClient beneficiaryClient;

    @BeforeEach
    void setUp() {
        when(beneficiaryClient.existsById("ben-valid", "client-1")).thenReturn(true);
        when(beneficiaryClient.existsById("ben-unknown", "client-1")).thenReturn(false);
    }

    @Test
    void shouldCreateExecuteAndForbidSubsequentCancelEndToEnd() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest(
                "ben-valid",
                "011 780 0000123456789012 34",
                new BigDecimal("450.00"),
                "Paiement facture",
                TransferType.INSTANTANE
        );

        MvcResult createResult = mockMvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").isNotEmpty())
                .andExpect(jsonPath("$.etat").value("PENDING"))
                .andExpect(jsonPath("$.montant").value(450.00))
                .andReturn();

        JsonNode json = objectMapper.readTree(createResult.getResponse().getContentAsString());
        String id = json.get("id").asText();

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> mockMvc.perform(get("/api/transfers/{id}", id).header("Authorization", "Bearer " + token("client-1")))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.etat").value("PENDING")));

        mockMvc.perform(patch("/api/transfers/{id}/execute", id).header("Authorization", "Bearer " + token("admin", "ADMIN")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("EXECUTED"));

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> mockMvc.perform(get("/api/transfers/status/EXECUTED").header("Authorization", "Bearer " + token("client-1")))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[?(@.id == '" + id + "')]").exists()));

        mockMvc.perform(patch("/api/transfers/{id}/cancel", id).header("Authorization", "Bearer " + token("client-1")))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409));
    }

    @Test
    void shouldReturn400WhenAmountIs100OrLess() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest(
                "ben-valid",
                "011780000012345678901234",
                new BigDecimal("100.00"),
                "Trop petit",
                TransferType.NORMAL
        );

        mockMvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenBeneficiaryDoesNotExist() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest(
                "ben-unknown",
                "011780000012345678901234",
                new BigDecimal("300.00"),
                "Test",
                TransferType.NORMAL
        );

        mockMvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldReturn400WhenBalanceIsInsufficient() throws Exception {
        CreateTransferRequest request = new CreateTransferRequest(
                "ben-valid",
                "011780000012345678901999",
                new BigDecimal("300.00"),
                "Solde nul",
                TransferType.NORMAL
        );

        mockMvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenTransferNotFound() throws Exception {
        mockMvc.perform(get("/api/transfers/{id}", "non-existent-id").header("Authorization", "Bearer " + token("client-1")))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void shouldIsolateTransfersAndRestrictExecutionToAdmin() throws Exception {
        MvcResult createResult = mockMvc.perform(post("/api/transfers").header("Authorization", "Bearer " + token("client-1"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CreateTransferRequest(
                                "ben-valid", "011780000012345678901234", new BigDecimal("250.00"), "Isolation", TransferType.NORMAL))))
                .andExpect(status().isCreated()).andReturn();
        String id = objectMapper.readTree(createResult.getResponse().getContentAsString()).get("id").asText();

        mockMvc.perform(get("/api/transfers/{id}", id).header("Authorization", "Bearer " + token("client-2")))
                .andExpect(status().isNotFound());
        mockMvc.perform(get("/api/transfers").header("Authorization", "Bearer " + token("client-2")))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[?(@.id == '" + id + "')]").doesNotExist());
        mockMvc.perform(patch("/api/transfers/{id}/execute", id).header("Authorization", "Bearer " + token("client-1")))
                .andExpect(status().isForbidden());
        mockMvc.perform(patch("/api/transfers/{id}/execute", id).header("Authorization", "Bearer " + token("admin", "ADMIN")))
                .andExpect(status().isOk());
    }
}
