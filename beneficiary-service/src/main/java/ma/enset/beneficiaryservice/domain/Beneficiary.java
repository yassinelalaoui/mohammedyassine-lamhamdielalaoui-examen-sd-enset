package ma.enset.beneficiaryservice.domain;

import lombok.Getter;
import ma.enset.beneficiaryservice.exception.InvalidBeneficiaryDataException;

@Getter
public class Beneficiary {

    private final String id;
    private final String nom;
    private final String prenom;
    private final String rib;
    private final BeneficiaryType typePersonne;
    private final String clientId;

    public Beneficiary(String id, String nom, String prenom, String rib, BeneficiaryType typePersonne) {
        this(id, nom, prenom, rib, typePersonne, null);
    }

    public Beneficiary(String id, String nom, String prenom, String rib, BeneficiaryType typePersonne, String clientId) {
        validate(id, nom, prenom, rib, typePersonne);
        this.id = id.trim();
        this.nom = nom.trim();
        this.prenom = prenom == null ? "" : prenom.trim();
        this.rib = rib.replaceAll("\\s+", "");
        this.typePersonne = typePersonne;
        this.clientId = clientId;
    }

    /**
     * Valide les invariants métier d'un bénéficiaire selon son type (PHYSIQUE ou MORALE).
     * - PHYSIQUE : nom et prénom obligatoires.
     * - MORALE : nom (raison sociale) obligatoire ; prénom optionnel.
     */
    public static void validate(String id, String nom, String prenom, String rib, BeneficiaryType typePersonne) {
        if (isBlank(id)) {
            throw new InvalidBeneficiaryDataException("L'identifiant du bénéficiaire est obligatoire.");
        }
        if (typePersonne == null) {
            throw new InvalidBeneficiaryDataException("Le type de personne (PHYSIQUE ou MORALE) est obligatoire.");
        }
        if (isBlank(nom)) {
            throw new InvalidBeneficiaryDataException(
                    typePersonne == BeneficiaryType.MORALE
                            ? "La raison sociale (nom) est obligatoire pour une personne morale."
                            : "Le nom est obligatoire pour une personne physique."
            );
        }
        if (typePersonne == BeneficiaryType.PHYSIQUE && isBlank(prenom)) {
            throw new InvalidBeneficiaryDataException("Le prénom est obligatoire pour une personne physique.");
        }
        if (isBlank(rib)) {
            throw new InvalidBeneficiaryDataException("Le RIB du bénéficiaire est obligatoire.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
