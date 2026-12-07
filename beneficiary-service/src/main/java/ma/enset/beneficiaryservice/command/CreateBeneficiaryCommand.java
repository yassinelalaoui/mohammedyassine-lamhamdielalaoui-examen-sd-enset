package ma.enset.beneficiaryservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CreateBeneficiaryCommand {

    @TargetAggregateIdentifier
    private final String id;
    private final String nom;
    private final String prenom;
    private final String rib;
    private final BeneficiaryType typePersonne;
    private final String clientId;
}
