package ma.enset.transferservice.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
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

import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TransferControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockitoBean
    private BeneficiaryClient beneficiaryClient;

    @BeforeEach
    void setUp() {
        when(beneficiaryClient.existsById("ben-valid")).thenReturn(true);
        when(beneficiaryClient.existsById("ben-unknown")).thenReturn(false);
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

        MvcResult createResult = mockMvc.perform(post("/api/transfers")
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
                .untilAsserted(() -> mockMvc.perform(get("/api/transfers/{id}", id))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.etat").value("PENDING")));

        mockMvc.perform(patch("/api/transfers/{id}/execute", id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.etat").value("EXECUTED"));

        Awaitility.await()
                .atMost(Duration.ofSeconds(5))
                .untilAsserted(() -> mockMvc.perform(get("/api/transfers/status/EXECUTED"))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$[?(@.id == '" + id + "')]").exists()));

        mockMvc.perform(patch("/api/transfers/{id}/cancel", id))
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

        mockMvc.perform(post("/api/transfers")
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

        mockMvc.perform(post("/api/transfers")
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

        mockMvc.perform(post("/api/transfers")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400));
    }

    @Test
    void shouldReturn404WhenTransferNotFound() throws Exception {
        mockMvc.perform(get("/api/transfers/{id}", "non-existent-id"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }
}
