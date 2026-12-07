package ma.enset.chatbotservice.llm;

/**
 * Définition d'un outil MCP transmis au fournisseur LLM.
 */
public record LlmToolDefinition(
        String name,
        String description,
        String inputSchemaJson
) {
}
