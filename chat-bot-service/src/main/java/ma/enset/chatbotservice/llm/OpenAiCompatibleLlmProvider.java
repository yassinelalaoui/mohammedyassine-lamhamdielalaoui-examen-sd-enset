package ma.enset.chatbotservice.llm;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import com.fasterxml.jackson.databind.node.ObjectNode;
import ma.enset.chatbotservice.exception.LlmUnavailableException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;
import org.springframework.web.client.RestClientResponseException;

import java.util.ArrayList;
import java.util.List;

/**
 * Implémentation compatible API OpenAI Chat Completions (/chat/completions)
 * prenant en charge l'appel d'outils et la configuration externe.
 */
@Component
public class OpenAiCompatibleLlmProvider implements LlmProvider {

    private final LlmProperties properties;
    private final ObjectMapper objectMapper;
    private final RestClient restClient;

    @Autowired
    public OpenAiCompatibleLlmProvider(
            LlmProperties properties,
            ObjectMapper objectMapper,
            RestClient.Builder restClientBuilder
    ) {
        this.properties = properties;
        this.objectMapper = objectMapper;
        this.restClient = restClientBuilder
                .baseUrl(properties.getBaseUrl())
                .build();
    }

    @Override
    public LlmCompletionResult complete(List<LlmMessage> messages, List<LlmToolDefinition> tools) {
        if (properties.getApiKey() == null || properties.getApiKey().isBlank()) {
            throw new LlmUnavailableException(
                    "Le fournisseur LLM n'est pas configuré (variable AI_API_KEY manquante)."
            );
        }

        ObjectNode requestBody = buildRequestPayload(messages, tools);

        try {
            String rawResponse = restClient.post()
                    .uri("/chat/completions")
                    .contentType(MediaType.APPLICATION_JSON)
                    .header("Authorization", "Bearer " + properties.getApiKey().trim())
                    .body(requestBody)
                    .retrieve()
                    .body(String.class);

            return parseResponse(rawResponse);
        } catch (RestClientResponseException ex) {
            throw new LlmUnavailableException(
                    String.format("Le fournisseur LLM (%s) a renvoyé une erreur HTTP %d.",
                            properties.getProvider(), ex.getStatusCode().value()),
                    ex
            );
        } catch (ResourceAccessException ex) {
            throw new LlmUnavailableException(
                    String.format("Le fournisseur LLM (%s) est actuellement injoignable.",
                            properties.getProvider()),
                    ex
            );
        } catch (LlmUnavailableException ex) {
            throw ex;
        } catch (Exception ex) {
            throw new LlmUnavailableException(
                    "Erreur lors du traitement de la réponse du fournisseur LLM.",
                    ex
            );
        }
    }

    @Override
    public String getProviderName() {
        return properties.getProvider();
    }

    @Override
    public String getModelName() {
        return properties.getModel();
    }

    private ObjectNode buildRequestPayload(List<LlmMessage> messages, List<LlmToolDefinition> tools) {
        ObjectNode root = objectMapper.createObjectNode();
        root.put("model", properties.getModel());
        root.put("temperature", 0.1);

        ArrayNode messagesArray = root.putArray("messages");
        for (LlmMessage msg : messages) {
            ObjectNode msgNode = messagesArray.addObject();
            msgNode.put("role", msg.role());
            if (msg.content() != null) {
                msgNode.put("content", msg.content());
            } else {
                msgNode.putNull("content");
            }
            if (msg.toolCallId() != null) {
                msgNode.put("tool_call_id", msg.toolCallId());
            }
            if (msg.toolCalls() != null && !msg.toolCalls().isEmpty()) {
                ArrayNode tcArray = msgNode.putArray("tool_calls");
                for (LlmToolCall tc : msg.toolCalls()) {
                    ObjectNode tcNode = tcArray.addObject();
                    tcNode.put("id", tc.id());
                    tcNode.put("type", "function");
                    ObjectNode fnNode = tcNode.putObject("function");
                    fnNode.put("name", tc.name());
                    fnNode.put("arguments", tc.argumentsJson() != null ? tc.argumentsJson() : "{}");
                }
            }
        }

        if (tools != null && !tools.isEmpty()) {
            ArrayNode toolsArray = root.putArray("tools");
            for (LlmToolDefinition tool : tools) {
                ObjectNode toolNode = toolsArray.addObject();
                toolNode.put("type", "function");
                ObjectNode fnNode = toolNode.putObject("function");
                fnNode.put("name", tool.name());
                fnNode.put("description", tool.description());
                try {
                    JsonNode schemaNode = objectMapper.readTree(tool.inputSchemaJson());
                    fnNode.set("parameters", schemaNode);
                } catch (Exception e) {
                    ObjectNode fallback = fnNode.putObject("parameters");
                    fallback.put("type", "object");
                }
            }
            root.put("tool_choice", "auto");
        }
        return root;
    }

    private LlmCompletionResult parseResponse(String rawResponse) throws Exception {
        if (rawResponse == null || rawResponse.isBlank()) {
            throw new LlmUnavailableException("Réponse vide reçue du fournisseur LLM.");
        }

        JsonNode root = objectMapper.readTree(rawResponse);
        JsonNode choices = root.path("choices");
        if (!choices.isArray() || choices.isEmpty()) {
            throw new LlmUnavailableException("Réponse invalide du fournisseur LLM : aucun choix retourné.");
        }

        JsonNode messageNode = choices.get(0).path("message");
        JsonNode toolCallsNode = messageNode.path("tool_calls");

        if (toolCallsNode.isArray() && !toolCallsNode.isEmpty()) {
            List<LlmToolCall> toolCalls = new ArrayList<>();
            for (JsonNode tcNode : toolCallsNode) {
                String id = tcNode.path("id").asText();
                JsonNode fnNode = tcNode.path("function");
                String name = fnNode.path("name").asText();
                String args = fnNode.path("arguments").asText("{}");
                toolCalls.add(new LlmToolCall(id, name, args));
            }
            return LlmCompletionResult.withToolCalls(toolCalls);
        }

        String content = messageNode.path("content").asText("");
        if (content.isBlank()) {
            throw new LlmUnavailableException("Réponse textuelle vide reçue du fournisseur LLM.");
        }
        return LlmCompletionResult.text(content);
    }
}
