package ma.enset.transferservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.transferservice.domain.TransferType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@AllArgsConstructor
public class CreateTransferCommand {

    @TargetAggregateIdentifier
    private final String id;
    private final String beneficiaryId;
    private final String ribSource;
    private final BigDecimal montant;
    private final String description;
    private final LocalDateTime date;
    private final TransferType type;
    private final String clientId;

    public CreateTransferCommand(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                                 String description, LocalDateTime date, TransferType type) {
        this(id, beneficiaryId, ribSource, montant, description, date, type, null);
    }
}
