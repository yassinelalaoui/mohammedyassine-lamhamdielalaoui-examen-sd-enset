package ma.enset.chatbotservice.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import ma.enset.chatbotservice.dto.ChatRequest;
import ma.enset.chatbotservice.dto.ChatResponse;
import ma.enset.chatbotservice.security.ClientContext;
import ma.enset.chatbotservice.service.ChatOrchestrator;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * API REST du chatbot bancaire (lecture seule via outils MCP).
 */
@RestController
@RequestMapping("/api/chat")
@RequiredArgsConstructor
public class ChatController {

    private final ChatOrchestrator chatOrchestrator;

    @PostMapping
    public ResponseEntity<ChatResponse> chat(
            @Valid @RequestBody ChatRequest request,
            @RequestHeader(value = "X-Client-Id", required = false) String headerClientId,
            @RequestHeader(value = "X-Client-Role", required = false, defaultValue = "CLIENT") String headerRole
    ) {
        String effectiveClientId = (headerClientId != null && !headerClientId.isBlank())
                ? headerClientId.trim()
                : request.getClientId();

        ClientContext clientContext = new ClientContext(effectiveClientId, headerRole);
        ChatResponse response = chatOrchestrator.processQuestion(request.getMessage().trim(), clientContext);
        return ResponseEntity.ok(response);
    }
}
