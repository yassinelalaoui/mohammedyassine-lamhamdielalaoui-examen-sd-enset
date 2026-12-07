package ma.enset.gatewayservice.security;

import io.jsonwebtoken.JwtException;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.reactive.AutoConfigureWebTestClient;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.test.web.reactive.server.WebTestClient;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@SpringBootTest(
        webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT,
        properties = "eureka.client.enabled=false"
)
@AutoConfigureWebTestClient
class GatewaySecurityIntegrationTest {

    @Autowired
    private WebTestClient webTestClient;

    @Autowired
    private JwtService jwtService;

    @Test
    void shouldAuthenticateClientAndReturnJwtToken() {
        webTestClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"username\":\"client-1\",\"password\":\"client123\"}")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.token").isNotEmpty()
                .jsonPath("$.clientId").isEqualTo("client-1")
                .jsonPath("$.role").isEqualTo("CLIENT");
    }

    @Test
    void shouldRejectInvalidCredentials() {
        webTestClient.post()
                .uri("/api/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue("{\"username\":\"client-1\",\"password\":\"wrong\"}")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldRejectProtectedEndpointWithoutToken() {
        webTestClient.get()
                .uri("/api/auth/me")
                .exchange()
                .expectStatus().isUnauthorized();
    }

    @Test
    void shouldReturnPrincipalForValidJwtToken() {
        String token = jwtService.generateToken(new JwtUserPrincipal("client-1", "Yassine Alami", "CLIENT"));

        webTestClient.get()
                .uri("/api/auth/me")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + token)
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.clientId").isEqualTo("client-1")
                .jsonPath("$.role").isEqualTo("CLIENT");
    }

    @Test
    void shouldForbidClientFromExecutingOrRejectingTransfer() {
        String clientToken = jwtService.generateToken(new JwtUserPrincipal("client-1", "Yassine Alami", "CLIENT"));

        webTestClient.patch()
                .uri("/api/transfers/t-1/execute")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + clientToken)
                .exchange()
                .expectStatus().isForbidden();

        webTestClient.patch()
                .uri("/api/transfers/t-1/reject")
                .header(HttpHeaders.AUTHORIZATION, "Bearer " + clientToken)
                .exchange()
                .expectStatus().isForbidden();
    }

    @Test
    void shouldRejectTamperedJwtToken() {
        String token = jwtService.generateToken(new JwtUserPrincipal("client-1", "Yassine Alami", "CLIENT"));
        int lastDot = token.lastIndexOf('.');
        char firstSigChar = token.charAt(lastDot + 1);
        char replacement = firstSigChar == 'a' ? 'b' : 'a';
        String tampered = token.substring(0, lastDot + 1) + replacement + token.substring(lastDot + 2);

        assertThat(token).isNotBlank();
        assertThatThrownBy(() -> jwtService.parseAndValidate(tampered))
                .isInstanceOf(JwtException.class);
    }
}
