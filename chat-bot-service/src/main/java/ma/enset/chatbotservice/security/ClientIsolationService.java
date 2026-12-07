package ma.enset.chatbotservice.security;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.node.ArrayNode;
import lombok.RequiredArgsConstructor;
import ma.enset.chatbotservice.exception.ClientAccessDeniedException;
import org.springframework.stereotype.Service;

/**
 * Applique l'isolation des données par client sur les résultats des outils MCP.
 * En mode ADMIN, toutes les données sont visibles. En mode CLIENT, seules les données
 * appartenant au client (lorsque clientId est renseigné) sont accessibles.
 * L'application complète côté microservices métier et JWT sera finalisée en Phase 12.
 */
@Service
@RequiredArgsConstructor
public class ClientIsolationService {

    private final ObjectMapper objectMapper;

    public void validateContext(ClientContext context) {
        if (context == null) {
            throw new ClientAccessDeniedException("Contexte client manquant : accès refusé.");
        }
        if (!context.isAdmin() && !context.hasClientId()) {
            throw new ClientAccessDeniedException("Identifiant client requis pour consulter les données bancaires.");
        }
    }

    public String enforceIsolation(String rawJson, ClientContext context) {
        validateContext(context);
        if (context.isAdmin() || rawJson == null || rawJson.isBlank()) {
            return rawJson;
        }

        try {
            JsonNode root = objectMapper.readTree(rawJson);
            if (root.isArray()) {
                ArrayNode filtered = objectMapper.createArrayNode();
                for (JsonNode item : root) {
                    if (isAllowedForClient(item, context.clientId())) {
                        filtered.add(item);
                    }
                }
                return objectMapper.writeValueAsString(filtered);
            }
            if (root.isObject() && !isAllowedForClient(root, context.clientId())) {
                throw new ClientAccessDeniedException(
                        "Accès refusé : cette ressource appartient à un autre client."
                );
            }
            return rawJson;
        } catch (ClientAccessDeniedException ex) {
            throw ex;
        } catch (Exception ex) {
            return rawJson;
        }
    }

    private boolean isAllowedForClient(JsonNode node, String clientId) {
        if (!node.hasNonNull("clientId") || node.get("clientId").asText().isBlank()) {
            return true;
        }
        return clientId.trim().equals(node.get("clientId").asText().trim());
    }
}
