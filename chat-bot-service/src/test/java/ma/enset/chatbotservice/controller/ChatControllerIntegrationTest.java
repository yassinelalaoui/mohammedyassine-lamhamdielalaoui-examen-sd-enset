package ma.enset.chatbotservice.controller;

import ma.enset.chatbotservice.client.BeneficiaryReadClient;
import ma.enset.chatbotservice.client.TransferReadClient;
import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
import ma.enset.chatbotservice.exception.LlmUnavailableException;
import ma.enset.chatbotservice.llm.LlmCompletionResult;
import ma.enset.chatbotservice.llm.LlmProvider;
import ma.enset.chatbotservice.llm.LlmToolCall;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.List;

import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class ChatControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private LlmProvider llmProvider;

    @MockitoBean
    private BeneficiaryReadClient beneficiaryReadClient;

    @MockitoBean
    private TransferReadClient transferReadClient;

    @Test
    void shouldAnswerChatQuestionUsingMcpTool() throws Exception {
        when(beneficiaryReadClient.getAllBeneficiaries()).thenReturn(List.of(
                new BeneficiarySummaryDto("b-1", "Alami", "Sara", "007780000012345678901234", "PHYSIQUE", "client-1")
        ));
        when(llmProvider.getProviderName()).thenReturn("openai");
        when(llmProvider.getModelName()).thenReturn("gpt-4o-mini");
        when(llmProvider.complete(anyList(), anyList()))
                .thenReturn(LlmCompletionResult.withToolCalls(List.of(
                        new LlmToolCall("call-1", "getAllBeneficiaries", "{}")
                )))
                .thenReturn(LlmCompletionResult.text("Vous avez 1 bénéficiaire : Sara Alami."));

        mockMvc.perform(post("/api/chat")
                        .header("X-Client-Id", "client-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"Quels sont mes bénéficiaires ?\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.reply").value("Vous avez 1 bénéficiaire : Sara Alami."))
                .andExpect(jsonPath("$.toolsUsed[0]").value("getAllBeneficiaries"))
                .andExpect(jsonPath("$.provider").value("openai"));
    }

    @Test
    void shouldReturnBadRequestWhenMessageIsBlank() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .header("X-Client-Id", "client-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"   \"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void shouldReturnForbiddenWhenClientIdMissing() throws Exception {
        mockMvc.perform(post("/api/chat")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"Bonjour\"}"))
                .andExpect(status().isForbidden());
    }

    @Test
    void shouldReturnServiceUnavailableWhenLlmIsDown() throws Exception {
        when(llmProvider.complete(anyList(), anyList()))
                .thenThrow(new LlmUnavailableException("Fournisseur LLM indisponible"));

        mockMvc.perform(post("/api/chat")
                        .header("X-Client-Id", "client-1")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"message\": \"Bonjour\"}"))
                .andExpect(status().isServiceUnavailable())
                .andExpect(jsonPath("$.message").value("Fournisseur LLM indisponible"));
    }
}
