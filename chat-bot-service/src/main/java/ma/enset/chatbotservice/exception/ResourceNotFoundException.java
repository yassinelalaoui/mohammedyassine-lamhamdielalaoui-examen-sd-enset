package ma.enset.chatbotservice.exception;

/**
 * Levée lorsqu'une ressource demandée (bénéficiaire ou virement) est introuvable (HTTP 404).
 */
public class ResourceNotFoundException extends RuntimeException {
    public ResourceNotFoundException(String message) {
        super(message);
    }
}
