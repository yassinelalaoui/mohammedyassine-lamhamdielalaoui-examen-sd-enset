package ma.enset.beneficiaryservice.aggregate;

import ma.enset.beneficiaryservice.command.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.domain.Beneficiary;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import ma.enset.beneficiaryservice.event.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.infrastructure.RibValidationService;
import org.axonframework.commandhandling.CommandHandler;
import org.axonframework.eventsourcing.EventSourcingHandler;
import org.axonframework.modelling.command.AggregateIdentifier;
import org.axonframework.modelling.command.AggregateLifecycle;
import org.axonframework.spring.stereotype.Aggregate;

@Aggregate
public class BeneficiaryAggregate {

    @AggregateIdentifier
    private String id;
    private String nom;
    private String prenom;
    private String rib;
    private BeneficiaryType typePersonne;

    protected BeneficiaryAggregate() {
        // Constructeur sans argument requis par Axon Framework
    }

    @CommandHandler
    public BeneficiaryAggregate(CreateBeneficiaryCommand command, RibValidationService ribValidationService) {
        Beneficiary.validate(
                command.getId(),
                command.getNom(),
                command.getPrenom(),
                command.getRib(),
                command.getTypePersonne()
        );
        ribValidationService.validateRib(command.getRib());

        String normalizedId = command.getId().trim();
        String normalizedNom = command.getNom().trim();
        String normalizedPrenom = command.getPrenom() == null ? "" : command.getPrenom().trim();
        String normalizedRib = command.getRib().replaceAll("\\s+", "");

        AggregateLifecycle.apply(new BeneficiaryCreatedEvent(
                normalizedId,
                normalizedNom,
                normalizedPrenom,
                normalizedRib,
                command.getTypePersonne()
        ));
    }

    @EventSourcingHandler
    public void on(BeneficiaryCreatedEvent event) {
        this.id = event.getId();
        this.nom = event.getNom();
        this.prenom = event.getPrenom();
        this.rib = event.getRib();
        this.typePersonne = event.getTypePersonne();
    }
}
