package ma.enset.transferservice.infrastructure;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestClient;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;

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
        return existsById(beneficiaryId, null);
    }

    @Override
    public boolean existsById(String beneficiaryId, String clientId) {
        try {
            var request = restClient.get()
                    .uri("/api/beneficiaries/{id}", beneficiaryId)
                    ;
            if (RequestContextHolder.getRequestAttributes() instanceof ServletRequestAttributes attrs) {
                String authorization = attrs.getRequest().getHeader("Authorization");
                if (authorization != null) request.header("Authorization", authorization);
            }
            request.retrieve()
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
