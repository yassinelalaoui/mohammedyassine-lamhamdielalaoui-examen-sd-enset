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
    private String clientId;

    public BeneficiarySummaryDto(String id, String nom, String prenom, String rib, String typePersonne) {
        this(id, nom, prenom, rib, typePersonne, null);
    }
}
