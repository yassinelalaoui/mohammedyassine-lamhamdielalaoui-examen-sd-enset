package ma.enset.beneficiaryservice.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryResponse {
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private BeneficiaryType typePersonne;
    private String clientId;
}
