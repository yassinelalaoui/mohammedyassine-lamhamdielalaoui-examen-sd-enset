package ma.enset.transferservice.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;

@Component
public class JwtIdentityInterceptor implements HandlerInterceptor {
    private final SecretKey key;
    public JwtIdentityInterceptor(@Value("${jwt.secret:}") String secret) {
        if (secret == null || secret.isBlank()) throw new IllegalStateException("JWT_SECRET requis pour transfer-service.");
        byte[] bytes;
        try { bytes = Decoders.BASE64.decode(secret); if (bytes.length < 32) bytes = secret.getBytes(StandardCharsets.UTF_8); }
        catch (IllegalArgumentException ex) { bytes = secret.getBytes(StandardCharsets.UTF_8); }
        key = Keys.hmacShaKeyFor(bytes);
    }
    @Override public boolean preHandle(HttpServletRequest request, HttpServletResponse response, Object handler) throws Exception {
        String authorization = request.getHeader("Authorization");
        if (authorization == null || !authorization.startsWith("Bearer ")) { response.sendError(401); return false; }
        try {
            Claims claims = Jwts.parser().verifyWith(key).build().parseSignedClaims(authorization.substring(7)).getPayload();
            String id = claims.getSubject(); String role = claims.get("role", String.class);
            if (id == null || id.isBlank() || role == null) { response.sendError(403); return false; }
            request.setAttribute(ClientIdentity.ATTRIBUTE, id);
            request.setAttribute(ClientIdentity.ATTRIBUTE + ".role", role);
            return true;
        } catch (JwtException | IllegalArgumentException ex) { response.sendError(401); return false; }
    }
}
