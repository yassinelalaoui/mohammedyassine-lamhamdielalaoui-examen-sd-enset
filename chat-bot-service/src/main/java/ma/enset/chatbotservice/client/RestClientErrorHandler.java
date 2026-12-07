package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.exception.ResourceNotFoundException;
import ma.enset.chatbotservice.exception.UpstreamServiceException;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import java.util.function.Supplier;

/**
 * Utilitaire partagé pour exécuter les appels HTTP GET en lecture seule et traduire les erreurs.
 */
final class RestClientErrorHandler {

    private RestClientErrorHandler() {
    }

    static <T> T execute(String serviceName, String notFoundMessage, Supplier<T> call) {
        try {
            return call.get();
        } catch (RestClientResponseException ex) {
            if (ex.getStatusCode() == HttpStatus.NOT_FOUND) {
                throw new ResourceNotFoundException(notFoundMessage);
            }
            throw new UpstreamServiceException(
                    String.format("Erreur HTTP %d lors de l'appel à %s", ex.getStatusCode().value(), serviceName),
                    ex
            );
        } catch (ResourceAccessException ex) {
            throw new UpstreamServiceException(
                    String.format("Le microservice %s est actuellement indisponible", serviceName),
                    ex
            );
        }
    }
}
