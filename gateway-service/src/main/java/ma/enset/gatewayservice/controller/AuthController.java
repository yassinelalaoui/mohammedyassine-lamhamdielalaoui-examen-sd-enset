package ma.enset.gatewayservice.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import lombok.RequiredArgsConstructor;
import ma.enset.gatewayservice.security.JwtService;
import ma.enset.gatewayservice.security.JwtUserPrincipal;
import ma.enset.gatewayservice.security.UserAccountStore;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import reactor.core.publisher.Mono;

import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
public class AuthController {

    private final UserAccountStore userAccountStore;
    private final JwtService jwtService;

    public record LoginRequest(
            @NotBlank(message = "L'identifiant est obligatoire.") String username,
            @NotBlank(message = "Le mot de passe est obligatoire.") String password
    ) {
    }

    public record LoginResponse(
            String token,
            String clientId,
            String displayName,
            String role,
            long expiresInMs
    ) {
    }

    @PostMapping("/login")
    public Mono<ResponseEntity<Object>> login(@Valid @RequestBody LoginRequest request) {
        return Mono.justOrEmpty(userAccountStore.authenticate(request.username(), request.password()))
                .<ResponseEntity<Object>>map(user -> {
                    String token = jwtService.generateToken(user);
                    return ResponseEntity.ok(new LoginResponse(
                            token,
                            user.clientId(),
                            user.displayName(),
                            user.role(),
                            jwtService.getExpirationMs()
                    ));
                })
                .defaultIfEmpty(ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("status", 401, "message", "Identifiant ou mot de passe invalide.")));
    }

    @GetMapping("/me")
    public Mono<ResponseEntity<JwtUserPrincipal>> me(Authentication authentication) {
        if (authentication != null && authentication.getPrincipal() instanceof JwtUserPrincipal principal) {
            return Mono.just(ResponseEntity.ok(principal));
        }
        return Mono.just(ResponseEntity.status(HttpStatus.UNAUTHORIZED).build());
    }
}
