package ma.enset.gatewayservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.stereotype.Service;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.util.Date;

/**
 * Service de génération et de validation des jetons JWT (HS256).
 */
@Service
public class JwtService {

    private final JwtProperties properties;

    public JwtService(JwtProperties properties) {
        this.properties = properties;
    }

    public String generateToken(JwtUserPrincipal user) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + properties.getExpirationMs());

        return Jwts.builder()
                .subject(user.clientId())
                .claim("displayName", user.displayName())
                .claim("role", user.role())
                .issuedAt(now)
                .expiration(expiry)
                .signWith(getSigningKey())
                .compact();
    }

    public JwtUserPrincipal parseAndValidate(String token) {
        Claims claims = Jwts.parser()
                .verifyWith(getSigningKey())
                .build()
                .parseSignedClaims(token)
                .getPayload();

        String clientId = claims.getSubject();
        String displayName = claims.get("displayName", String.class);
        String role = claims.get("role", String.class);

        return new JwtUserPrincipal(clientId, displayName, role);
    }

    public long getExpirationMs() {
        return properties.getExpirationMs();
    }

    private SecretKey getSigningKey() {
        String secret = properties.getSecret();
        if (secret == null || secret.isBlank()) {
            throw new IllegalStateException("La propriété jwt.secret (JWT_SECRET) est obligatoire.");
        }
        try {
            byte[] keyBytes = Decoders.BASE64.decode(secret);
            if (keyBytes.length >= 32) {
                return Keys.hmacShaKeyFor(keyBytes);
            }
        } catch (IllegalArgumentException ignored) {
            // Fallback UTF-8 si le secret n'est pas encodé en Base64
        }
        byte[] rawBytes = secret.getBytes(StandardCharsets.UTF_8);
        return Keys.hmacShaKeyFor(rawBytes);
    }
}
