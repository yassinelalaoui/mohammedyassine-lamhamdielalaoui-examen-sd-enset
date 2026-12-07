package ma.enset.chatbotservice.exception;

/**
 * Levée lorsqu'un client tente d'accéder aux données d'un autre client ou sans contexte valide.
 */
public class ClientAccessDeniedException extends RuntimeException {
    public ClientAccessDeniedException(String message) {
        super(message);
    }
}
