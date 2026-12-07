package ma.enset.transferservice.infrastructure;

/**
 * Contrat d'intégration pour vérifier l'existence d'un bénéficiaire
 * sans accéder directement à la base de données du Beneficiary Service.
 */
public interface BeneficiaryClient {

    boolean existsById(String beneficiaryId);

    default boolean existsById(String beneficiaryId, String clientId) {
        return existsById(beneficiaryId);
    }
}
