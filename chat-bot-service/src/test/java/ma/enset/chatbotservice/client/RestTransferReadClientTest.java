package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.TransferSummaryDto;
import ma.enset.chatbotservice.exception.ResourceNotFoundException;
import ma.enset.chatbotservice.exception.UpstreamServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestTransferReadClientTest {

    private MockRestServiceServer server;
    private RestTransferReadClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new RestTransferReadClient(builder, "http://localhost:8082");
    }

    @Test
    void shouldReturnAllTransfers() {
        String json = """
                [
                  {
                    "id": "t-1",
                    "beneficiaryId": "b-1",
                    "ribSource": "007780000099999999999999",
                    "montant": 1500.00,
                    "description": "Loyer",
                    "date": "2026-12-07T10:00:00",
                    "type": "NORMAL",
                    "etat": "EXECUTED"
                  }
                ]
                """;
        server.expect(requestTo("http://localhost:8082/api/transfers"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<TransferSummaryDto> result = client.getAllTransfers();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("t-1");
        assertThat(result.getFirst().getMontant()).isEqualByComparingTo(new BigDecimal("1500.00"));
        assertThat(result.getFirst().getEtat()).isEqualTo("EXECUTED");
        server.verify();
    }

    @Test
    void shouldReturnTransferById() {
        String json = """
                {
                  "id": "t-1",
                  "beneficiaryId": "b-1",
                  "ribSource": "007780000099999999999999",
                  "montant": 250.50,
                  "description": "Facture",
                  "date": "2026-12-07T10:00:00",
                  "type": "INSTANT",
                  "etat": "PENDING"
                }
                """;
        server.expect(requestTo("http://localhost:8082/api/transfers/t-1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        TransferSummaryDto result = client.getTransferById("t-1");

        assertThat(result.getId()).isEqualTo("t-1");
        assertThat(result.getType()).isEqualTo("INSTANT");
        server.verify();
    }

    @Test
    void shouldReturnTransfersByStatus() {
        String json = """
                [
                  {
                    "id": "t-2",
                    "beneficiaryId": "b-1",
                    "ribSource": "007780000099999999999999",
                    "montant": 500.00,
                    "description": "Achat",
                    "date": "2026-12-07T10:05:00",
                    "type": "NORMAL",
                    "etat": "PENDING"
                  }
                ]
                """;
        server.expect(requestTo("http://localhost:8082/api/transfers/status/PENDING"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<TransferSummaryDto> result = client.getTransfersByStatus("PENDING");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getEtat()).isEqualTo("PENDING");
        server.verify();
    }

    @Test
    void shouldReturnTransfersByBeneficiary() {
        String json = """
                [
                  {
                    "id": "t-3",
                    "beneficiaryId": "b-42",
                    "ribSource": "007780000099999999999999",
                    "montant": 900.00,
                    "description": "Virement",
                    "date": "2026-12-07T10:10:00",
                    "type": "NORMAL",
                    "etat": "EXECUTED"
                  }
                ]
                """;
        server.expect(requestTo("http://localhost:8082/api/transfers/beneficiary/b-42"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<TransferSummaryDto> result = client.getTransfersByBeneficiary("b-42");

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getBeneficiaryId()).isEqualTo("b-42");
        server.verify();
    }

    @Test
    void shouldThrowResourceNotFoundWhenTransferDoesNotExist() {
        server.expect(requestTo("http://localhost:8082/api/transfers/missing"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.getTransferById("missing"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("missing");
        server.verify();
    }

    @Test
    void shouldThrowUpstreamServiceExceptionWhenServiceIsUnreachable() {
        server.expect(requestTo("http://localhost:8082/api/transfers"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new ResourceAccessException("Connection refused");
                });

        assertThatThrownBy(() -> client.getAllTransfers())
                .isInstanceOf(UpstreamServiceException.class)
                .hasMessageContaining("indisponible");
        server.verify();
    }
}
