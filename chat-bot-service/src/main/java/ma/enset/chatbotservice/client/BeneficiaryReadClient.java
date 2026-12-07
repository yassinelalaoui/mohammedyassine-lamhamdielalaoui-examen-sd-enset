package ma.enset.chatbotservice.client;

import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;

import java.util.List;

/**
 * Contrat de lecture seule vers beneficiary-service.
 */
public interface BeneficiaryReadClient {

    List<BeneficiarySummaryDto> getAllBeneficiaries();

    BeneficiarySummaryDto getBeneficiaryById(String id);
}
