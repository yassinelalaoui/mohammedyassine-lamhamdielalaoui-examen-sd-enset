package ma.enset.chatbotservice.llm;

import com.fasterxml.jackson.databind.ObjectMapper;
import ma.enset.chatbotservice.exception.LlmUnavailableException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.test.web.client.MockRestServiceServer;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClient;

import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.header;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.method;
import static org.springframework.test.web.client.match.MockRestRequestMatchers.requestTo;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withStatus;
import static org.springframework.test.web.client.response.MockRestResponseCreators.withSuccess;

class OpenAiCompatibleLlmProviderTest {

    private LlmProperties properties;
    private MockRestServiceServer server;
    private OpenAiCompatibleLlmProvider provider;

    @BeforeEach
    void setUp() {
        properties = new LlmProperties();
        properties.setProvider("openai");
        properties.setModel("gpt-4o-mini");
        properties.setBaseUrl("https://api.example.test/v1");
        properties.setApiKey("test-key-placeholder");

        RestClient.Builder builder = RestClient.builder();
        server = MockRestServiceServer.bindTo(builder).build();
        provider = new OpenAiCompatibleLlmProvider(properties, new ObjectMapper(), builder);
    }

    @Test
    void shouldReturnTextCompletion() {
        String responseJson = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": "Vous avez 2 virements exécutés."
                      }
                    }
                  ]
                }
                """;
        server.expect(requestTo("https://api.example.test/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andExpect(header("Authorization", "Bearer test-key-placeholder"))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        LlmCompletionResult result = provider.complete(
                List.of(LlmMessage.user("Combien de virements exécutés ?")),
                List.of()
        );

        assertThat(result.hasToolCalls()).isFalse();
        assertThat(result.content()).isEqualTo("Vous avez 2 virements exécutés.");
        server.verify();
    }

    @Test
    void shouldParseToolCallCompletion() {
        String responseJson = """
                {
                  "choices": [
                    {
                      "message": {
                        "role": "assistant",
                        "content": null,
                        "tool_calls": [
                          {
                            "id": "call_1",
                            "type": "function",
                            "function": {
                              "name": "getTransfersByStatus",
                              "arguments": "{\\"status\\":\\"EXECUTED\\"}"
                            }
                          }
                        ]
                      }
                    }
                  ]
                }
                """;
        server.expect(requestTo("https://api.example.test/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withSuccess(responseJson, MediaType.APPLICATION_JSON));

        LlmCompletionResult result = provider.complete(
                List.of(LlmMessage.user("Liste mes virements exécutés")),
                List.of(new LlmToolDefinition("getTransfersByStatus", "Desc", "{\"type\":\"object\"}"))
        );

        assertThat(result.hasToolCalls()).isTrue();
        assertThat(result.toolCalls()).hasSize(1);
        assertThat(result.toolCalls().getFirst().name()).isEqualTo("getTransfersByStatus");
        assertThat(result.toolCalls().getFirst().argumentsJson()).contains("EXECUTED");
        server.verify();
    }

    @Test
    void shouldThrowLlmUnavailableWhenApiKeyMissing() {
        properties.setApiKey("");

        assertThatThrownBy(() -> provider.complete(List.of(LlmMessage.user("Bonjour")), List.of()))
                .isInstanceOf(LlmUnavailableException.class)
                .hasMessageContaining("AI_API_KEY");
    }

    @Test
    void shouldThrowLlmUnavailableOnHttpError() {
        server.expect(requestTo("https://api.example.test/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(withStatus(HttpStatus.SERVICE_UNAVAILABLE));

        assertThatThrownBy(() -> provider.complete(List.of(LlmMessage.user("Bonjour")), List.of()))
                .isInstanceOf(LlmUnavailableException.class)
                .hasMessageContaining("503");
        server.verify();
    }

    @Test
    void shouldThrowLlmUnavailableWhenUnreachable() {
        server.expect(requestTo("https://api.example.test/v1/chat/completions"))
                .andExpect(method(HttpMethod.POST))
                .andRespond(request -> {
                    throw new ResourceAccessException("Timeout");
                });

        assertThatThrownBy(() -> provider.complete(List.of(LlmMessage.user("Bonjour")), List.of()))
                .isInstanceOf(LlmUnavailableException.class)
                .hasMessageContaining("injoignable");
        server.verify();
    }
}
