package ma.enset.beneficiaryservice.event;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;

@Getter
@AllArgsConstructor
public class BeneficiaryCreatedEvent {

    private final String id;
    private final String nom;
    private final String prenom;
    private final String rib;
    private final BeneficiaryType typePersonne;
}
