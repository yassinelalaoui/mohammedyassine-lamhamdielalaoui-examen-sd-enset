package ma.enset.chatbotservice.security;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.chatbotservice.exception.ClientAccessDeniedException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class ClientIsolationServiceTest {

    private ClientIsolationService service;

    @BeforeEach
    void setUp() {
        service = new ClientIsolationService(new ObjectMapper());
    }

    @Test
    void shouldRejectMissingClientIdForClientRole() {
        ClientContext context = new ClientContext(null, "CLIENT");

        assertThatThrownBy(() -> service.validateContext(context))
                .isInstanceOf(ClientAccessDeniedException.class);
    }

    @Test
    void shouldFilterArrayItemsBelongingToOtherClients() {
        String json = """
                [
                  {"id": "b-1", "nom": "Alami", "clientId": "client-1"},
                  {"id": "b-2", "nom": "Bennani", "clientId": "client-2"}
                ]
                """;
        String filtered = service.enforceIsolation(json, new ClientContext("client-1", "CLIENT"));

        assertThat(filtered).contains("b-1").doesNotContain("b-2");
    }

    @Test
    void shouldDenySingleObjectBelongingToAnotherClient() {
        String json = """
                {"id": "t-1", "montant": 500, "clientId": "client-2"}
                """;

        assertThatThrownBy(() -> service.enforceIsolation(json, new ClientContext("client-1", "CLIENT")))
                .isInstanceOf(ClientAccessDeniedException.class)
                .hasMessageContaining("autre client");
    }

    @Test
    void shouldAllowAdminToSeeAllRecords() {
        String json = """
                [
                  {"id": "b-1", "clientId": "client-1"},
                  {"id": "b-2", "clientId": "client-2"}
                ]
                """;
        String result = service.enforceIsolation(json, new ClientContext(null, "ADMIN"));

        assertThat(result).contains("b-1").contains("b-2");
    }
}
