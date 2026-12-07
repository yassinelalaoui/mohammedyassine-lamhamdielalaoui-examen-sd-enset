package ma.enset.chatbotservice.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.chatbotservice.dto.ChatResponse;
import ma.enset.chatbotservice.exception.ClientAccessDeniedException;
import ma.enset.chatbotservice.exception.LlmUnavailableException;
import ma.enset.chatbotservice.exception.UpstreamServiceException;
import ma.enset.chatbotservice.llm.LlmCompletionResult;
import ma.enset.chatbotservice.llm.LlmProvider;
import ma.enset.chatbotservice.llm.LlmToolCall;
import ma.enset.chatbotservice.security.ClientContext;
import ma.enset.chatbotservice.security.ClientIsolationService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.definition.ToolDefinition;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ChatOrchestratorTest {

    @Mock
    private LlmProvider llmProvider;

    @Mock
    private ToolCallbackProvider toolCallbackProvider;

    @Mock
    private ToolCallback getTransfersByStatusCallback;

    private ChatOrchestrator orchestrator;

    @BeforeEach
    void setUp() {
        orchestrator = new ChatOrchestrator(
                llmProvider,
                toolCallbackProvider,
                new ClientIsolationService(new ObjectMapper())
        );
    }

    private void stubToolCallback(String name, String response) {
        ToolDefinition definition = ToolDefinition.builder()
                .name(name)
                .description("Outil de lecture")
                .inputSchema("{\"type\":\"object\"}")
                .build();
        when(getTransfersByStatusCallback.getToolDefinition()).thenReturn(definition);
        when(getTransfersByStatusCallback.call("{\"status\":\"EXECUTED\"}")).thenReturn(response);
        when(toolCallbackProvider.getToolCallbacks()).thenReturn(new ToolCallback[]{getTransfersByStatusCallback});
    }

    @Test
    void shouldExecuteMcpToolAndReturnFrenchReply() {
        stubToolCallback("getTransfersByStatus", "[{\"id\":\"t-1\",\"montant\":1500,\"clientId\":\"client-1\"}]");
        when(llmProvider.getProviderName()).thenReturn("openai");
        when(llmProvider.getModelName()).thenReturn("gpt-4o-mini");
        when(llmProvider.complete(anyList(), anyList()))
                .thenReturn(LlmCompletionResult.withToolCalls(List.of(
                        new LlmToolCall("call-1", "getTransfersByStatus", "{\"status\":\"EXECUTED\"}")
                )))
                .thenReturn(LlmCompletionResult.text("Vous avez 1 virement exécuté d'un montant de 1500 DH."));

        ChatResponse response = orchestrator.processQuestion(
                "Quels sont mes virements exécutés ?",
                new ClientContext("client-1", "CLIENT")
        );

        assertThat(response.getReply()).contains("1500 DH");
        assertThat(response.getToolsUsed()).containsExactly("getTransfersByStatus");
        assertThat(response.getProvider()).isEqualTo("openai");
        assertThat(response.getModel()).isEqualTo("gpt-4o-mini");
    }

    @Test
    void shouldHandleUpstreamMicroserviceUnavailabilityGracefully() {
        ToolDefinition definition = ToolDefinition.builder()
                .name("getTransfersByStatus")
                .description("Outil de lecture")
                .inputSchema("{\"type\":\"object\"}")
                .build();
        when(getTransfersByStatusCallback.getToolDefinition()).thenReturn(definition);
        when(getTransfersByStatusCallback.call("{\"status\":\"EXECUTED\"}"))
                .thenThrow(new UpstreamServiceException("Le microservice transfer-service est indisponible"));
        when(toolCallbackProvider.getToolCallbacks()).thenReturn(new ToolCallback[]{getTransfersByStatusCallback});
        when(llmProvider.getProviderName()).thenReturn("openai");
        when(llmProvider.getModelName()).thenReturn("gpt-4o-mini");
        when(llmProvider.complete(anyList(), anyList()))
                .thenReturn(LlmCompletionResult.withToolCalls(List.of(
                        new LlmToolCall("call-1", "getTransfersByStatus", "{\"status\":\"EXECUTED\"}")
                )))
                .thenReturn(LlmCompletionResult.text("Le service des virements est actuellement indisponible."));

        ChatResponse response = orchestrator.processQuestion(
                "Mes virements ?",
                new ClientContext("client-1", "CLIENT")
        );

        assertThat(response.getReply()).contains("indisponible");
    }

    @Test
    void shouldPropagateLlmUnavailableException() {
        when(toolCallbackProvider.getToolCallbacks()).thenReturn(new ToolCallback[]{});
        when(llmProvider.complete(anyList(), anyList()))
                .thenThrow(new LlmUnavailableException("LLM indisponible"));

        assertThatThrownBy(() -> orchestrator.processQuestion(
                "Bonjour",
                new ClientContext("client-1", "CLIENT")
        )).isInstanceOf(LlmUnavailableException.class);
    }

    @Test
    void shouldDenyCrossClientSingleResourceAccess() {
        stubToolCallback("getTransfersByStatus", "{\"id\":\"t-9\",\"clientId\":\"client-2\"}");
        when(llmProvider.complete(anyList(), anyList()))
                .thenReturn(LlmCompletionResult.withToolCalls(List.of(
                        new LlmToolCall("call-1", "getTransfersByStatus", "{\"status\":\"EXECUTED\"}")
                )));

        assertThatThrownBy(() -> orchestrator.processQuestion(
                "Détails du virement",
                new ClientContext("client-1", "CLIENT")
        )).isInstanceOf(ClientAccessDeniedException.class);
    }
}
