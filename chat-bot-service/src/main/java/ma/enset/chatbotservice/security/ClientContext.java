package ma.enset.chatbotservice.security;

/**
 * Contexte de l'utilisateur appelant le chatbot, préparé pour l'intégration JWT (Phase 12).
 */
public record ClientContext(String clientId, String role) {

    public boolean isAdmin() {
        return role != null && "ADMIN".equalsIgnoreCase(role.trim());
    }

    public boolean hasClientId() {
        return clientId != null && !clientId.isBlank();
    }
}
