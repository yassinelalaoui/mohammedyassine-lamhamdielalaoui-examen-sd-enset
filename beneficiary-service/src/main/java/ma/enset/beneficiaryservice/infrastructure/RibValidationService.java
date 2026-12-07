package ma.enset.beneficiaryservice.infrastructure;

/**
 * Contrat de validation du RIB bancaire.
 * Isolé derrière une interface afin de pouvoir remplacer la simulation POC
 * par un véritable client REST vers un référentiel bancaire externe.
 */
public interface RibValidationService {

    /**
     * Valide le format et l'authenticité (simulée) d'un RIB marocain.
     *
     * @param rib RIB à valider
     * @throws ma.enset.beneficiaryservice.exception.InvalidRibException si le RIB est vide, mal formaté ou rejeté
     */
    void validateRib(String rib);
}
