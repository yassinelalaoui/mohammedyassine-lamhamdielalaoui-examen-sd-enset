package ma.enset.configservice;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.client.TestRestTemplate;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class ConfigServiceApplicationTests {

    @Autowired
    private TestRestTemplate restTemplate;

    @Test
    void actuatorHealthShouldBeUp() {
        ResponseEntity<String> response = restTemplate.getForEntity("/actuator/health", String.class);
        assertThat(response.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(response.getBody()).contains("\"status\":\"UP\"");
    }

    @Test
    void shouldServeConfigurationsFromConfigRepo() {
        ResponseEntity<String> beneficiaryConfig = restTemplate.getForEntity("/beneficiary-service/default", String.class);
        assertThat(beneficiaryConfig.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(beneficiaryConfig.getBody()).contains("8081");

        ResponseEntity<String> transferConfig = restTemplate.getForEntity("/transfer-service/default", String.class);
        assertThat(transferConfig.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(transferConfig.getBody()).contains("8082");

        ResponseEntity<String> gatewayConfig = restTemplate.getForEntity("/gateway-service/default", String.class);
        assertThat(gatewayConfig.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(gatewayConfig.getBody()).contains("/api/beneficiaries/**");

        ResponseEntity<String> chatConfig = restTemplate.getForEntity("/chat-bot-service/default", String.class);
        assertThat(chatConfig.getStatusCode()).isEqualTo(HttpStatus.OK);
        assertThat(chatConfig.getBody()).contains("8083");
    }
}
