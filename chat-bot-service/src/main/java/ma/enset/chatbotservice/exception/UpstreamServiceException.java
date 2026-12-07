package ma.enset.chatbotservice.exception;

/**
 * Levée lorsqu'un microservice métier est indisponible ou renvoie une erreur HTTP inattendue.
 */
public class UpstreamServiceException extends RuntimeException {
    public UpstreamServiceException(String message) {
        super(message);
    }

    public UpstreamServiceException(String message, Throwable cause) {
        super(message, cause);
    }
}
