package ma.enset.beneficiaryservice.infrastructure;

import ma.enset.beneficiaryservice.exception.InvalidRibException;
import org.springframework.stereotype.Service;

import java.util.regex.Pattern;

/**
 * Implémentation POC simulant la validation d'un RIB marocain via un service REST externe.
 *
 * <p><b>Hypothèses retenues pour la validation du RIB marocain :</b></p>
 * <ul>
 *   <li>Un RIB marocain est composé de exactement 24 chiffres (après suppression des espaces) :
 *       3 chiffres code banque + 3 chiffres code ville + 16 chiffres numéro de compte + 2 chiffres clé RIB.</li>
 *   <li>Le code banque (3 premiers chiffres) ne peut pas être {@code 000}.</li>
 *   <li>La clé RIB (2 derniers chiffres) ne peut pas être {@code 00}.</li>
 *   <li>Un RIB composé uniquement du même chiffre répété (ex. {@code 1111...1111}) est considéré invalide.</li>
 * </ul>
 *
 * <p><i>Note :</i> Cette classe simule un appel REST externe et ne constitue pas une vérification
 * bancaire réelle auprès de Bank Al-Maghrib ou du SIMT.</p>
 */
@Service
public class SimulatedRibValidationService implements RibValidationService {

    private static final Pattern MOROCCAN_RIB_PATTERN = Pattern.compile("^[0-9]{24}$");

    @Override
    public void validateRib(String rib) {
        if (rib == null || rib.trim().isEmpty()) {
            throw new InvalidRibException("Le RIB ne peut pas être vide.");
        }

        String normalizedRib = rib.replaceAll("\\s+", "");
        if (!MOROCCAN_RIB_PATTERN.matcher(normalizedRib).matches()) {
            throw new InvalidRibException(
                    "Format de RIB marocain invalide : exactement 24 chiffres sont attendus."
            );
        }

        if (!simulateExternalRestRibCheck(normalizedRib)) {
            throw new InvalidRibException(
                    "Le RIB '" + normalizedRib + "' a été rejeté par le service de validation externe (simulé)."
            );
        }
    }

    /**
     * Méthode privée simulant l'appel à un service REST externe de vérification bancaire.
     */
    private boolean simulateExternalRestRibCheck(String normalizedRib) {
        String bankCode = normalizedRib.substring(0, 3);
        String ribKey = normalizedRib.substring(22, 24);

        if ("000".equals(bankCode) || "00".equals(ribKey)) {
            return false;
        }

        // Rejeter les RIBs triviaux composés d'un seul chiffre répété 24 fois
        char firstChar = normalizedRib.charAt(0);
        boolean allSameDigit = normalizedRib.chars().allMatch(c -> c == firstChar);
        return !allSameDigit;
    }
}
