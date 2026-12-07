package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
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

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class RestBeneficiaryReadClientTest {

    private MockRestServiceServer server;
    private RestBeneficiaryReadClient client;

    @BeforeEach
    void setUp() {
        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        client = new RestBeneficiaryReadClient(builder, "http://localhost:8081");
    }

    @Test
    void shouldReturnAllBeneficiaries() {
        String json = """
                [
                  {"id": "b-1", "nom": "Alami", "prenom": "Sara", "rib": "007780000012345678901234", "typePersonne": "PHYSIQUE"}
                ]
                """;
        server.expect(requestTo("http://localhost:8081/api/beneficiaries"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        List<BeneficiarySummaryDto> result = client.getAllBeneficiaries();

        assertThat(result).hasSize(1);
        assertThat(result.getFirst().getId()).isEqualTo("b-1");
        assertThat(result.getFirst().getNom()).isEqualTo("Alami");
        server.verify();
    }

    @Test
    void shouldReturnBeneficiaryById() {
        String json = """
                {"id": "b-1", "nom": "Alami", "prenom": "Sara", "rib": "007780000012345678901234", "typePersonne": "PHYSIQUE"}
                """;
        server.expect(requestTo("http://localhost:8081/api/beneficiaries/b-1"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withSuccess(json, MediaType.APPLICATION_JSON));

        BeneficiarySummaryDto result = client.getBeneficiaryById("b-1");

        assertThat(result.getId()).isEqualTo("b-1");
        assertThat(result.getRib()).isEqualTo("007780000012345678901234");
        server.verify();
    }

    @Test
    void shouldThrowResourceNotFoundWhenBeneficiaryDoesNotExist() {
        server.expect(requestTo("http://localhost:8081/api/beneficiaries/unknown"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.NOT_FOUND));

        assertThatThrownBy(() -> client.getBeneficiaryById("unknown"))
                .isInstanceOf(ResourceNotFoundException.class)
                .hasMessageContaining("unknown");
        server.verify();
    }

    @Test
    void shouldThrowUpstreamServiceExceptionOnHttpServerError() {
        server.expect(requestTo("http://localhost:8081/api/beneficiaries"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> client.getAllBeneficiaries())
                .isInstanceOf(UpstreamServiceException.class)
                .hasMessageContaining("503");
        server.verify();
    }

    @Test
    void shouldThrowUpstreamServiceExceptionWhenServiceIsUnreachable() {
        server.expect(requestTo("http://localhost:8081/api/beneficiaries"))
                .andExpect(method(HttpMethod.GET))
                .andRespond(request -> {
                    throw new ResourceAccessException("Connection refused");
                });

        assertThatThrownBy(() -> client.getAllBeneficiaries())
                .isInstanceOf(UpstreamServiceException.class)
                .hasMessageContaining("indisponible");
        server.verify();
    }
}
