package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.TransferSummaryDto;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.core.ParameterizedTypeReference;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClient;

import java.util.Collections;
import java.util.List;

/**
 * Client HTTP en lecture seule interrogeant les endpoints GET de transfer-service.
 */
@Component
public class RestTransferReadClient implements TransferReadClient {

    private static final String SERVICE_NAME = "transfer-service";
    private static final ParameterizedTypeReference<List<TransferSummaryDto>> LIST_TYPE =
            new ParameterizedTypeReference<>() {};

    private final RestClient restClient;

    @Autowired
    public RestTransferReadClient(
            RestClient.Builder restClientBuilder,
            @Value("${transfer.service.url:http://localhost:8082}") String baseUrl
    ) {
        this.restClient = restClientBuilder.baseUrl(baseUrl).build();
    }

    @Override
    public List<TransferSummaryDto> getAllTransfers() {
        return getTransferList("/api/transfers", "Aucun virement trouvé");
    }

    @Override
    public TransferSummaryDto getTransferById(String id) {
        return RestClientErrorHandler.execute(
                SERVICE_NAME,
                "Virement introuvable avec l'identifiant : " + id,
                () -> restClient.get()
                        .uri("/api/transfers/{id}", id)
                        .retrieve()
                        .body(TransferSummaryDto.class)
        );
    }

    @Override
    public List<TransferSummaryDto> getTransfersByStatus(String status) {
        return getTransferList(
                "/api/transfers/status/{status}",
                "Aucun virement trouvé pour le statut : " + status,
                status
        );
    }

    @Override
    public List<TransferSummaryDto> getTransfersByBeneficiary(String beneficiaryId) {
        return getTransferList(
                "/api/transfers/beneficiary/{beneficiaryId}",
                "Aucun virement trouvé pour le bénéficiaire : " + beneficiaryId,
                beneficiaryId
        );
    }

    private List<TransferSummaryDto> getTransferList(String uri, String notFoundMessage, Object... uriVars) {
        List<TransferSummaryDto> result = RestClientErrorHandler.execute(
                SERVICE_NAME,
                notFoundMessage,
                () -> restClient.get()
                        .uri(uri, uriVars)
                        .retrieve()
                        .body(LIST_TYPE)
        );
        return result != null ? result : Collections.emptyList();
    }
}
