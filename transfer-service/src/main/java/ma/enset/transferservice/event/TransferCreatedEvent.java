package ma.enset.transferservice.event;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.domain.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class TransferCreatedEvent {

    private final String id;
    private final String beneficiaryId;
    private final String ribSource;
    private final BigDecimal montant;
    private final String description;
    private final LocalDateTime date;
    private final TransferType type;
    private final TransferStatus etat;
    private final String clientId;

    public TransferCreatedEvent(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                                String description, LocalDateTime date, TransferType type, TransferStatus etat) {
        this(id, beneficiaryId, ribSource, montant, description, date, type, etat, null);
    }
}
