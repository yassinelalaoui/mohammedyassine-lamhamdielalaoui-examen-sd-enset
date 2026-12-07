package ma.enset.chatbotservice.service;

import lombok.RequiredArgsConstructor;
import ma.enset.chatbotservice.dto.ChatResponse;
import ma.enset.chatbotservice.exception.ClientAccessDeniedException;
import ma.enset.chatbotservice.exception.LlmUnavailableException;
import ma.enset.chatbotservice.exception.ResourceNotFoundException;
import ma.enset.chatbotservice.exception.UpstreamServiceException;
import ma.enset.chatbotservice.llm.LlmCompletionResult;
import ma.enset.chatbotservice.llm.LlmMessage;
import ma.enset.chatbotservice.llm.LlmProvider;
import ma.enset.chatbotservice.llm.LlmToolCall;
import ma.enset.chatbotservice.llm.LlmToolDefinition;
import ma.enset.chatbotservice.security.ClientContext;
import ma.enset.chatbotservice.security.ClientIsolationService;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.stereotype.Service;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Function;
import java.util.stream.Collectors;

/**
 * Orchestrateur du chatbot bancaire : coordonne le fournisseur LLM et les outils MCP
 * en lecture seule avec isolation des données par client.
 */
@Service
@RequiredArgsConstructor
public class ChatOrchestrator {

    private static final int MAX_TOOL_ITERATIONS = 5;

    private static final String SYSTEM_PROMPT = """
            Tu es un assistant bancaire intelligent et professionnel.
            Règles strictes à respecter :
            1. Réponds toujours en français, de manière claire, concise et précise.
            2. Tu es strictement en lecture seule : tu ne peux jamais créer, modifier, supprimer, exécuter, rejeter ou annuler un virement ou un bénéficiaire.
            3. Utilise les outils MCP mis à ta disposition dès que la question porte sur des bénéficiaires ou des virements.
            4. N'invente JAMAIS de données bancaires (montants, RIB, identifiants, statuts, noms). Si une donnée est introuvable ou si un service est indisponible, indique-le honnêtement à l'utilisateur.
            """;

    private final LlmProvider llmProvider;
    private final ToolCallbackProvider toolCallbackProvider;
    private final ClientIsolationService clientIsolationService;

    public ChatResponse processQuestion(String question, ClientContext clientContext) {
        clientIsolationService.validateContext(clientContext);

        Map<String, ToolCallback> callbacksByName = Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .collect(Collectors.toMap(
                        cb -> cb.getToolDefinition().name(),
                        Function.identity(),
                        (first, second) -> first
                ));

        List<LlmToolDefinition> toolDefinitions = callbacksByName.values().stream()
                .map(cb -> new LlmToolDefinition(
                        cb.getToolDefinition().name(),
                        cb.getToolDefinition().description(),
                        cb.getToolDefinition().inputSchema()
                ))
                .toList();

        List<LlmMessage> messages = new ArrayList<>();
        messages.add(LlmMessage.system(SYSTEM_PROMPT));
        messages.add(LlmMessage.user(question));

        Set<String> toolsUsed = new LinkedHashSet<>();
        LlmCompletionResult result = llmProvider.complete(messages, toolDefinitions);

        int iteration = 0;
        while (result.hasToolCalls() && iteration < MAX_TOOL_ITERATIONS) {
            iteration++;
            messages.add(LlmMessage.assistantToolCalls(result.toolCalls()));

            for (LlmToolCall toolCall : result.toolCalls()) {
                String toolOutput = executeToolCall(toolCall, callbacksByName, clientContext);
                toolsUsed.add(toolCall.name());
                messages.add(LlmMessage.toolResult(toolCall.id(), toolOutput));
            }

            result = llmProvider.complete(messages, toolDefinitions);
        }

        if (result.hasToolCalls()) {
            throw new LlmUnavailableException(
                    "Le modèle a dépassé le nombre maximal d'appels d'outils autorisés."
            );
        }

        return new ChatResponse(
                result.content(),
                List.copyOf(toolsUsed),
                llmProvider.getProviderName(),
                llmProvider.getModelName()
        );
    }

    private String executeToolCall(
            LlmToolCall toolCall,
            Map<String, ToolCallback> callbacksByName,
            ClientContext clientContext
    ) {
        ToolCallback callback = callbacksByName.get(toolCall.name());
        if (callback == null) {
            return "{\"error\": \"Outil non autorisé ou introuvable : " + toolCall.name() + "\"}";
        }

        try {
            String args = (toolCall.argumentsJson() == null || toolCall.argumentsJson().isBlank())
                    ? "{}"
                    : toolCall.argumentsJson();
            String rawResult = callback.call(args);
            return clientIsolationService.enforceIsolation(rawResult, clientContext);
        } catch (ClientAccessDeniedException ex) {
            throw ex;
        } catch (ResourceNotFoundException | UpstreamServiceException | IllegalArgumentException ex) {
            return "{\"error\": \"" + sanitizeJsonMessage(ex.getMessage()) + "\"}";
        } catch (Exception ex) {
            Throwable cause = ex.getCause();
            if (cause instanceof ClientAccessDeniedException denied) {
                throw denied;
            }
            String message = cause != null ? cause.getMessage() : ex.getMessage();
            return "{\"error\": \"" + sanitizeJsonMessage(message) + "\"}";
        }
    }

    private String sanitizeJsonMessage(String message) {
        if (message == null) {
            return "Erreur lors de l'exécution de l'outil.";
        }
        return message.replace("\"", "'").replace("\n", " ");
    }
}
