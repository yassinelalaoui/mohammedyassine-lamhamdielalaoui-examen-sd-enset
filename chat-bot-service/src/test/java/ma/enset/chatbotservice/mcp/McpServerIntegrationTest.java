package ma.enset.chatbotservice.mcp;

import io.modelcontextprotocol.server.McpSyncServer;
import ma.enset.chatbotservice.client.BeneficiaryReadClient;
import ma.enset.chatbotservice.client.TransferReadClient;
import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
import ma.enset.chatbotservice.dto.TransferSummaryDto;
import org.junit.jupiter.api.Test;
import org.springframework.ai.tool.ToolCallback;
import org.springframework.ai.tool.ToolCallbackProvider;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.bean.override.mockito.MockitoBean;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@SpringBootTest
class McpServerIntegrationTest {

    private static final Set<String> EXPECTED_READ_ONLY_TOOLS = Set.of(
            "getAllBeneficiaries",
            "getBeneficiaryById",
            "getAllTransfers",
            "getTransferById",
            "getTransfersByStatus",
            "getTransfersByBeneficiary"
    );

    @Autowired
    private McpSyncServer mcpSyncServer;

    @Autowired
    private ToolCallbackProvider toolCallbackProvider;

    @MockitoBean
    private BeneficiaryReadClient beneficiaryReadClient;

    @MockitoBean
    private TransferReadClient transferReadClient;

    @Test
    void shouldStartMcpServerAndDiscoverOnlySixReadOnlyTools() {
        assertThat(mcpSyncServer).isNotNull();

        ToolCallback[] callbacks = toolCallbackProvider.getToolCallbacks();
        Set<String> discoveredNames = Arrays.stream(callbacks)
                .map(cb -> cb.getToolDefinition().name())
                .collect(Collectors.toSet());

        assertThat(discoveredNames).containsExactlyInAnyOrderElementsOf(EXPECTED_READ_ONLY_TOOLS);
        assertThat(discoveredNames).noneMatch(name ->
                name.startsWith("create")
                        || name.startsWith("update")
                        || name.startsWith("delete")
                        || name.startsWith("execute")
                        || name.startsWith("reject")
                        || name.startsWith("cancel")
        );
    }

    @Test
    void shouldInvokeDiscoveredMcpToolsSuccessfully() {
        when(beneficiaryReadClient.getAllBeneficiaries()).thenReturn(List.of(
                new BeneficiarySummaryDto("b-1", "Alami", "Sara", "007780000012345678901234", "PHYSIQUE")
        ));
        when(transferReadClient.getTransfersByStatus("EXECUTED")).thenReturn(List.of(
                new TransferSummaryDto(
                        "t-1", "b-1", "007780000099999999999999",
                        new BigDecimal("750.00"), "Loyer", LocalDateTime.of(2026, 12, 7, 10, 0),
                        "NORMAL", "EXECUTED"
                )
        ));

        ToolCallback getAllBeneficiariesTool = findTool("getAllBeneficiaries");
        ToolCallback getTransfersByStatusTool = findTool("getTransfersByStatus");

        String beneficiariesJson = getAllBeneficiariesTool.call("{}");
        String transfersJson = getTransfersByStatusTool.call("{\"status\":\"EXECUTED\"}");

        assertThat(beneficiariesJson).contains("Alami").contains("007780000012345678901234");
        assertThat(transfersJson).contains("t-1").contains("750.00").contains("EXECUTED");
    }

    private ToolCallback findTool(String name) {
        return Arrays.stream(toolCallbackProvider.getToolCallbacks())
                .filter(cb -> cb.getToolDefinition().name().equals(name))
                .findFirst()
                .orElseThrow(() -> new AssertionError("Outil MCP introuvable : " + name));
    }
}
