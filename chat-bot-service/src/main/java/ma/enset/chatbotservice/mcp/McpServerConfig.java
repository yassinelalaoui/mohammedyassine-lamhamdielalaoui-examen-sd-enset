package ma.enset.chatbotservice.mcp;

import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.ai.tool.method.MethodToolCallbackProvider;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/**
 * Enregistre les outils MCP en lecture seule auprès du serveur MCP Spring AI.
 */
@Configuration
public class McpServerConfig {

    @Bean
    public ToolCallbackProvider bankingToolCallbackProvider(BankingMcpTools bankingMcpTools) {
        return MethodToolCallbackProvider.builder()
                .toolObjects(bankingMcpTools)
                .build();
    }
}
