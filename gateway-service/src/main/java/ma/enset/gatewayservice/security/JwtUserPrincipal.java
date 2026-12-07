package ma.enset.gatewayservice.security;

/**
 * Identité extraite et vérifiée depuis le jeton JWT.
 */
public record JwtUserPrincipal(
        String clientId,
        String displayName,
        String role
) {
}
