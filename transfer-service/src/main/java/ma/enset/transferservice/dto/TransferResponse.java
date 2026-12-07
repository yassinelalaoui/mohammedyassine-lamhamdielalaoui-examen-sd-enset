package ma.enset.transferservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.domain.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferResponse {
    private String id;
    private String beneficiaryId;
    private String ribSource;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    private TransferType type;
    private TransferStatus etat;
    private String clientId;

    public TransferResponse(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                            String description, LocalDateTime date, TransferType type, TransferStatus etat) {
        this(id, beneficiaryId, ribSource, montant, description, date, type, etat, null);
    }
}
