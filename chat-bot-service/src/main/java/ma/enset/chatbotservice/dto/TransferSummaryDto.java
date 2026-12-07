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
}
