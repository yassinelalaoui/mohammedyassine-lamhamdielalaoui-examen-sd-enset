package ma.enset.gatewayservice.security;

import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.Optional;

/**
 * Référentiel d'utilisateurs de démonstration en mémoire pour le POC.
 * Limite documentée : à remplacer par une base utilisateurs ou un fournisseur OIDC en production.
 */
@Component
public class UserAccountStore {

    private record StoredUser(String clientId, String displayName, String role, String passwordHash) {
    }

    private final PasswordEncoder passwordEncoder = new BCryptPasswordEncoder();
    private final Map<String, StoredUser> users;

    public UserAccountStore() {
        this.users = Map.of(
                "client-1", new StoredUser("client-1", "Yassine Alami", "CLIENT", passwordEncoder.encode("client123")),
                "client-2", new StoredUser("client-2", "Sara Bennani", "CLIENT", passwordEncoder.encode("client234")),
                "admin", new StoredUser("admin", "Administrateur Banque", "ADMIN", passwordEncoder.encode("admin123"))
        );
    }

    public Optional<JwtUserPrincipal> authenticate(String username, String rawPassword) {
        if (username == null || rawPassword == null) {
            return Optional.empty();
        }
        StoredUser user = users.get(username.trim().toLowerCase());
        if (user == null || !passwordEncoder.matches(rawPassword, user.passwordHash())) {
            return Optional.empty();
        }
        return Optional.of(new JwtUserPrincipal(user.clientId(), user.displayName(), user.role()));
    }
}
