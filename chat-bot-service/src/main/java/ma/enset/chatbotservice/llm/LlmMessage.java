package ma.enset.chatbotservice.llm;

import java.util.List;

/**
 * Message échangé dans une conversation avec le fournisseur LLM.
 */
public record LlmMessage(
        String role,
        String content,
        String toolCallId,
        List<LlmToolCall> toolCalls
) {
    public static LlmMessage system(String content) {
        return new LlmMessage("system", content, null, null);
    }

    public static LlmMessage user(String content) {
        return new LlmMessage("user", content, null, null);
    }

    public static LlmMessage assistantToolCalls(List<LlmToolCall> toolCalls) {
        return new LlmMessage("assistant", null, null, toolCalls);
    }

    public static LlmMessage toolResult(String toolCallId, String content) {
        return new LlmMessage("tool", content, toolCallId, null);
    }
}
