package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

/**
 * Client HTTP en lecture seule interrogeant les endpoints GET de beneficiary-service.
 */
@Component
public class RestBeneficiaryReadClient implements BeneficiaryReadClient {

    private static final String SERVICE_NAME = "beneficiary-service";
    private static final ParameterizedTypeReference<List<BeneficiarySummaryDto>> LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    @Autowired
    public RestBeneficiaryReadClient(
            RestClient.Builder restClientBuilder,
            @Value("${beneficiary.service.url:http://localhost:8081}") String baseUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    public List<BeneficiarySummaryDto> getAllBeneficiaries() {
        List<BeneficiarySummaryDto> result = RestClientErrorHandler.execute(
                SERVICE_NAME,
                "Aucun bénéficiaire trouvé",
                () -> restClient.get()
                        .uri("/api/beneficiaries")
                        .retrieve()
                        .body(LIST_TYPE)
        );
        return result != null ? result : Collections.emptyList();
    }

    @Override
    public BeneficiarySummaryDto getBeneficiaryById(String id) {
        return RestClientErrorHandler.execute(
                SERVICE_NAME,
                "Bénéficiaire introuvable avec l'identifiant : " + id,
                () -> restClient.get()
                        .uri("/api/beneficiaries/{id}", id)
                        .retrieve()
                        .body(BeneficiarySummaryDto.class)
        );
    }
}
