package ma.enset.chatbotservice.llm;

import java.util.Collections;
import java.util.List;

/**
 * Réponse d'une itération d'inférence du fournisseur LLM.
 */
public record LlmCompletionResult(
        String content,
        List<LlmToolCall> toolCalls
) {
    public boolean hasToolCalls() {
        return toolCalls != null && !toolCalls.isEmpty();
    }

    public static LlmCompletionResult text(String content) {
        return new LlmCompletionResult(content, Collections.emptyList());
    }

    public static LlmCompletionResult withToolCalls(List<LlmToolCall> toolCalls) {
        return new LlmCompletionResult(null, toolCalls);
    }
}
