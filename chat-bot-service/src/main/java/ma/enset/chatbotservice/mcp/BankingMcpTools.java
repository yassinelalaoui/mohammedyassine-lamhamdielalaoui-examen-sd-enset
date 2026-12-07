package ma.enset.chatbotservice.mcp;

import lombok.RequiredArgsConstructor;
import ma.enset.chatbotservice.client.BeneficiaryReadClient;
import ma.enset.chatbotservice.client.TransferReadClient;
import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
import ma.enset.chatbotservice.dto.TransferSummaryDto;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.ai.tool.annotation.ToolParam;
import org.springframework.stereotype.Component;

import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Outils MCP en lecture seule exposés par chat-bot-service.
 * Aucune opération de création, modification, suppression ou exécution n'est exposée.
 */
@Component
@RequiredArgsConstructor
public class BankingMcpTools {

    private static final Set<String> VALID_TRANSFER_STATUSES = Set.of("PENDING", "EXECUTED", "REJECTED", "CANCELED");

    private final BeneficiaryReadClient beneficiaryReadClient;
    private final TransferReadClient transferReadClient;

    @Tool(
            name = "getAllBeneficiaries",
            description = "Récupère la liste complète des bénéficiaires bancaires en lecture seule."
    )
    public List<BeneficiarySummaryDto> getAllBeneficiaries() {
        return beneficiaryReadClient.getAllBeneficiaries();
    }

    @Tool(
            name = "getBeneficiaryById",
            description = "Récupère les détails d'un bénéficiaire bancaire par son identifiant unique."
    )
    public BeneficiarySummaryDto getBeneficiaryById(
            @ToolParam(description = "Identifiant unique du bénéficiaire") String id
    ) {
        requireNonBlank(id, "L'identifiant du bénéficiaire est obligatoire.");
        return beneficiaryReadClient.getBeneficiaryById(id.trim());
    }

    @Tool(
            name = "getAllTransfers",
            description = "Récupère la liste complète des virements bancaires en lecture seule."
    )
    public List<TransferSummaryDto> getAllTransfers() {
        return transferReadClient.getAllTransfers();
    }

    @Tool(
            name = "getTransferById",
            description = "Récupère les détails d'un virement bancaire par son identifiant unique."
    )
    public TransferSummaryDto getTransferById(
            @ToolParam(description = "Identifiant unique du virement") String id
    ) {
        requireNonBlank(id, "L'identifiant du virement est obligatoire.");
        return transferReadClient.getTransferById(id.trim());
    }

    @Tool(
            name = "getTransfersByStatus",
            description = "Récupère les virements bancaires filtrés par statut (PENDING, EXECUTED, REJECTED, CANCELED)."
    )
    public List<TransferSummaryDto> getTransfersByStatus(
            @ToolParam(description = "Statut du virement : PENDING, EXECUTED, REJECTED ou CANCELED") String status
    ) {
        requireNonBlank(status, "Le statut du virement est obligatoire.");
        String normalized = status.trim().toUpperCase(Locale.ROOT);
        if (!VALID_TRANSFER_STATUSES.contains(normalized)) {
            throw new IllegalArgumentException(
                    "Statut de virement invalide : " + status + ". Valeurs autorisées : PENDING, EXECUTED, REJECTED, CANCELED."
            );
        }
        return transferReadClient.getTransfersByStatus(normalized);
    }

    @Tool(
            name = "getTransfersByBeneficiary",
            description = "Récupère la liste des virements associés à un bénéficiaire donné."
    )
    public List<TransferSummaryDto> getTransfersByBeneficiary(
            @ToolParam(description = "Identifiant unique du bénéficiaire") String beneficiaryId
    ) {
        requireNonBlank(beneficiaryId, "L'identifiant du bénéficiaire est obligatoire.");
        return transferReadClient.getTransfersByBeneficiary(beneficiaryId.trim());
    }

    private void requireNonBlank(String value, String message) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }
}
