package ma.enset.chatbotservice.llm;

import java.util.List;

/**
 * Abstraction du fournisseur LLM permettant de changer de modèle ou de fournisseur
 * sans impacter l'orchestrateur de chat.
 */
public interface LlmProvider {

    LlmCompletionResult complete(List<LlmMessage> messages, List<LlmToolDefinition> tools);

    String getProviderName();

    String getModelName();
}
