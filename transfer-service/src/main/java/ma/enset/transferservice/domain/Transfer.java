package ma.enset.transferservice.domain;

import lombok.Getter;
import ma.enset.transferservice.exception.InvalidTransferDataException;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.regex.Pattern;

@Getter
public class Transfer {

    public static final BigDecimal MINIMUM_AMOUNT = new BigDecimal("100");
    private static final Pattern RIB_PATTERN = Pattern.compile("^[0-9]{24}$");

    private final String id;
    private final String beneficiaryId;
    private final String ribSource;
    private final BigDecimal montant;
    private final String description;
    private final LocalDateTime date;
    private final TransferType type;
    private final TransferStatus etat;

    public Transfer(
            String id,
            String beneficiaryId,
            String ribSource,
            BigDecimal montant,
            String description,
            LocalDateTime date,
            TransferType type
    ) {
        validateCreation(id, beneficiaryId, ribSource, montant, date, type);
        this.id = id.trim();
        this.beneficiaryId = beneficiaryId.trim();
        this.ribSource = ribSource.replaceAll("\\s+", "");
        this.montant = montant;
        this.description = description == null ? "" : description.trim();
        this.date = date;
        this.type = type;
        this.etat = TransferStatus.PENDING;
    }

    public static void validateCreation(
            String id,
            String beneficiaryId,
            String ribSource,
            BigDecimal montant,
            LocalDateTime date,
            TransferType type
    ) {
        if (isBlank(id)) {
            throw new InvalidTransferDataException("L'identifiant du virement est obligatoire.");
        }
        if (isBlank(beneficiaryId)) {
            throw new InvalidTransferDataException("L'identifiant du bénéficiaire est obligatoire.");
        }
        if (isBlank(ribSource)) {
            throw new InvalidTransferDataException("Le RIB source est obligatoire.");
        }
        String normalizedRib = ribSource.replaceAll("\\s+", "");
        if (!RIB_PATTERN.matcher(normalizedRib).matches()) {
            throw new InvalidTransferDataException("Format du RIB source invalide : 24 chiffres attendus.");
        }
        if (montant == null || montant.compareTo(MINIMUM_AMOUNT) <= 0) {
            throw new InvalidTransferDataException("Le montant du virement doit être strictement supérieur à 100 DH.");
        }
        if (date == null) {
            throw new InvalidTransferDataException("La date du virement est obligatoire.");
        }
        if (type == null) {
            throw new InvalidTransferDataException("Le type de virement (NORMAL ou INSTANTANE) est obligatoire.");
        }
    }

    private static boolean isBlank(String value) {
        return value == null || value.trim().isEmpty();
    }
}
