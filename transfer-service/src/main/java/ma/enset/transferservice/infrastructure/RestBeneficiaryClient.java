package ma.enset.transferservice.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;

@Service
public class RestBeneficiaryClient implements BeneficiaryClient {

    private final RestClient restClient;

    public RestBeneficiaryClient(@Value("${beneficiary.service.url:http://localhost:8081}") String beneficiaryServiceUrl) {
        this.restClient = RestClient.builder()
                .baseUrl(beneficiaryServiceUrl)
                .build();
    }

    @Override
    public boolean existsById(String beneficiaryId) {
        try {
            restClient.get()
                    .uri("/api/beneficiaries/{id}", beneficiaryId)
                    .retrieve()
                    .toBodilessEntity();
            return true;
        } catch (HttpClientErrorException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                return false;
            }
            throw ex;
        }
    }
}
