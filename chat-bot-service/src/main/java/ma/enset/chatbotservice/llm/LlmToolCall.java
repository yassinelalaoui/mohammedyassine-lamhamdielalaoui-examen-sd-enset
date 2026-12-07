package ma.enset.chatbotservice.llm;

/**
 * Représente un appel d'outil demandé par le modèle LLM.
 */
public record LlmToolCall(
        String id,
        String name,
        String argumentsJson
) {
}
