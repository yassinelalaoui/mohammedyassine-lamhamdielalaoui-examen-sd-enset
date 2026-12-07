package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.TransferSummaryDto;

import java.util.List;

/**
 * Contrat de lecture seule vers transfer-service.
 */
public interface TransferReadClient {

    List<TransferSummaryDto> getAllTransfers();

    TransferSummaryDto getTransferById(String id);

    List<TransferSummaryDto> getTransfersByStatus(String status);

    List<TransferSummaryDto> getTransfersByBeneficiary(String beneficiaryId);
}
