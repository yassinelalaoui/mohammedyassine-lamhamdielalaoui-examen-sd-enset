package ma.enset.chatbotservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class TransferSummaryDto {
    private String id;
    private String beneficiaryId;
    private String ribSource;
    private BigDecimal montant;
    private String description;
    private LocalDateTime date;
    private String type;
    private String etat;
    private String clientId;

    public TransferSummaryDto(
            String id,
            String beneficiaryId,
            String ribSource,
            BigDecimal montant,
            String description,
            LocalDateTime date,
            String type,
            String etat
    ) {
        this(id, beneficiaryId, ribSource, montant, description, date, type, etat, null);
    }
}
