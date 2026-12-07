package ma.enset.chatbotservice.exception;

/**
 * Levée lorsque le fournisseur LLM est indisponible, non configuré ou renvoie une erreur.
 */
public class LlmUnavailableException extends RuntimeException {
    public LlmUnavailableException(String message) {
        super(message);
    }

    public LlmUnavailableException(String message, Throwable cause) {
        super(message, cause);
    }
}
