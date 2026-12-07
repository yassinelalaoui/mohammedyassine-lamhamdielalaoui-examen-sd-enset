package ma.enset.transferservice.aggregate;

import ma.enset.transferservice.command.CancelTransferCommand;
import ma.enset.transferservice.command.CreateTransferCommand;
import ma.enset.transferservice.command.ExecuteTransferCommand;
import ma.enset.transferservice.command.RejectTransferCommand;
import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.domain.TransferType;
import ma.enset.transferservice.event.TransferCanceledEvent;
import ma.enset.transferservice.event.TransferCreatedEvent;
import ma.enset.transferservice.event.TransferExecutedEvent;
import ma.enset.transferservice.event.TransferRejectedEvent;
import ma.enset.transferservice.exception.BeneficiaryNotFoundException;
import ma.enset.transferservice.exception.InsufficientBalanceException;
import ma.enset.transferservice.exception.InvalidTransferDataException;
import ma.enset.transferservice.exception.InvalidTransferStateTransitionException;
import ma.enset.transferservice.infrastructure.BeneficiaryClient;
import ma.enset.transferservice.infrastructure.SimulatedAccountBalanceService;
import org.axonframework.test.aggregate.AggregateTestFixture;
import org.axonframework.test.aggregate.FixtureConfiguration;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

class TransferAggregateTest {

    private FixtureConfiguration<TransferAggregate> fixture;
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

    @BeforeEach
    void setUp() {
        fixture = new AggregateTestFixture<>(TransferAggregate.class);
        fixture.registerInjectableResource(new SimulatedAccountBalanceService());
        BeneficiaryClient beneficiaryClient = beneficiaryId -> "ben-valid".equals(beneficiaryId);
        fixture.registerInjectableResource(beneficiaryClient);
    }

    @Test
    void shouldCreateTransferInPendingState() {
        CreateTransferCommand command = new CreateTransferCommand(
                "trf-1", "ben-valid", "011780000012345678901234",
                new BigDecimal("250.00"), "Facture", now, TransferType.NORMAL
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferCreatedEvent(
                        "trf-1", "ben-valid", "011780000012345678901234",
                        new BigDecimal("250.00"), "Facture", now, TransferType.NORMAL, TransferStatus.PENDING
                ));
    }

    @Test
    void shouldRejectTransferWhenAmountIs100OrLess() {
        CreateTransferCommand command = new CreateTransferCommand(
                "trf-2", "ben-valid", "011780000012345678901234",
                new BigDecimal("100.00"), "Test", now, TransferType.NORMAL
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectException(InvalidTransferDataException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectTransferWhenBeneficiaryDoesNotExist() {
        CreateTransferCommand command = new CreateTransferCommand(
                "trf-3", "ben-unknown", "011780000012345678901234",
                new BigDecimal("200.00"), "Test", now, TransferType.NORMAL
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectException(BeneficiaryNotFoundException.class)
                .expectNoEvents();
    }

    @Test
    void shouldRejectTransferWhenBalanceIsInsufficient() {
        CreateTransferCommand command = new CreateTransferCommand(
                "trf-4", "ben-valid", "011780000012345678901999",
                new BigDecimal("200.00"), "Test", now, TransferType.INSTANTANE
        );

        fixture.givenNoPriorActivity()
                .when(command)
                .expectException(InsufficientBalanceException.class)
                .expectNoEvents();
    }

    @Test
    void shouldExecutePendingTransfer() {
        TransferCreatedEvent created = new TransferCreatedEvent(
                "trf-5", "ben-valid", "011780000012345678901234",
                new BigDecimal("300.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );

        fixture.given(created)
                .when(new ExecuteTransferCommand("trf-5"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferExecutedEvent("trf-5", TransferStatus.EXECUTED));
    }

    @Test
    void shouldRejectPendingTransfer() {
        TransferCreatedEvent created = new TransferCreatedEvent(
                "trf-6", "ben-valid", "011780000012345678901234",
                new BigDecimal("300.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );

        fixture.given(created)
                .when(new RejectTransferCommand("trf-6", "Plafond dépassé"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferRejectedEvent("trf-6", TransferStatus.REJECTED, "Plafond dépassé"));
    }

    @Test
    void shouldCancelPendingTransfer() {
        TransferCreatedEvent created = new TransferCreatedEvent(
                "trf-7", "ben-valid", "011780000012345678901234",
                new BigDecimal("300.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );

        fixture.given(created)
                .when(new CancelTransferCommand("trf-7"))
                .expectSuccessfulHandlerExecution()
                .expectEvents(new TransferCanceledEvent("trf-7", TransferStatus.CANCELED));
    }

    @Test
    void shouldForbidTransitionFromExecutedToCanceled() {
        TransferCreatedEvent created = new TransferCreatedEvent(
                "trf-8", "ben-valid", "011780000012345678901234",
                new BigDecimal("300.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );
        TransferExecutedEvent executed = new TransferExecutedEvent("trf-8", TransferStatus.EXECUTED);

        fixture.given(created, executed)
                .when(new CancelTransferCommand("trf-8"))
                .expectException(InvalidTransferStateTransitionException.class)
                .expectNoEvents();
    }

    @Test
    void shouldForbidTransitionFromRejectedToExecuted() {
        TransferCreatedEvent created = new TransferCreatedEvent(
                "trf-9", "ben-valid", "011780000012345678901234",
                new BigDecimal("300.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );
        TransferRejectedEvent rejected = new TransferRejectedEvent("trf-9", TransferStatus.REJECTED, "Refusé");

        fixture.given(created, rejected)
                .when(new ExecuteTransferCommand("trf-9"))
                .expectException(InvalidTransferStateTransitionException.class)
                .expectNoEvents();
    }
}
