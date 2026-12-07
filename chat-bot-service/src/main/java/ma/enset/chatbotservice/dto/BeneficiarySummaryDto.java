package ma.enset.chatbotservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiarySummaryDto {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private String typePersonne;
}
