package ma.enset.beneficiaryservice.aggregate;

import ma.enset.beneficiaryservice.command.CreateBeneficiaryCommand;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import ma.enset.beneficiaryservice.event.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.exception.InvalidBeneficiaryDataException;
import ma.enset.beneficiaryservice.exception.InvalidRibException;
import ma.enset.beneficiaryservice.infrastructure.SimulatedRibValidationService;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;
import static org.assertj.core.api.Assertions.assertThat;

class BeneficiaryAggregateTest {

    private FixtureConfiguration<BeneficiaryAggregate> fixture;

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(BeneficiaryAggregate.class);
        fixture.registerInjectableResource(new SimulatedRibValidationService());
    }

    @Test
    void shouldPublishBeneficiaryCreatedEventWhenCommandIsValid() {
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                "ben-100",
                "Alami",
                "Yassine",
                "011 780 0000123456789012 34",
                BeneficiaryType.PHYSIQUE,
                "client-1"
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectSuccessfulHandlerExecution()
                .expectEventsMatching(
                        org.axonframework.test.matchers.Matchers.exactSequenceOf(
                                org.axonframework.test.matchers.Matchers.messageWithPayload(
                                        org.hamcrest.Matchers.allOf(
                                                org.hamcrest.Matchers.instanceOf(BeneficiaryCreatedEvent.class),
                                                org.hamcrest.Matchers.hasProperty("id", org.hamcrest.Matchers.is("ben-100")),
                                                org.hamcrest.Matchers.hasProperty("clientId", org.hamcrest.Matchers.is("client-1")),
                                                org.hamcrest.Matchers.hasProperty("rib", org.hamcrest.Matchers.is("011780000012345678901234"))
                                        )
                                )
                        )
                );
    }

    @Test
    void shouldRejectCommandWhenRibIsInvalid() {
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                "ben-101",
                "Alami",
                "Yassine",
                "000780000012345678901234",
                BeneficiaryType.PHYSIQUE,
                "client-1"
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectException(InvalidRibException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectCommandWhenPhysiqueHasNoPrenom() {
        CreateBeneficiaryCommand command = new CreateBeneficiaryCommand(
                "ben-102",
                "Alami",
                "",
                "011780000012345678901234",
                BeneficiaryType.PHYSIQUE,
                "client-1"
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectException(InvalidBeneficiaryDataException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRebuildOwnerFromCreationEvent() {
        BeneficiaryAggregate aggregate = new BeneficiaryAggregate();
        aggregate.on(new BeneficiaryCreatedEvent("ben-1", "Alami", "Yassine",
                "011780000012345678901234", BeneficiaryType.PHYSIQUE, "client-1"));
        assertThat(ReflectionTestUtils.getField(aggregate, "clientId")).isEqualTo("client-1");
    }
}
