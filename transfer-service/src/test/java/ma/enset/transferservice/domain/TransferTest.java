package ma.enset.transferservice.domain;

import ma.enset.transferservice.exception.InvalidTransferDataException;
import ma.enset.transferservice.exception.InvalidTransferStateTransitionException;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class TransferTest {

    @Test
    void shouldCreateValidTransferWithPendingStatus() {
        Transfer transfer = new Transfer(
                "trf-1",
                "ben-1",
                "011 780 0000123456789012 34",
                new BigDecimal("250.00"),
                "Loyer",
                LocalDateTime.now(),
                TransferType.NORMAL
        );

        assertThat(transfer.getEtat()).isEqualTo(TransferStatus.PENDING);
        assertThat(transfer.getRibSource()).isEqualTo("011780000012345678901234");
    }

    @Test
    void shouldRejectAmountEqualToOrLessThan100() {
        assertThatThrownBy(() -> new Transfer(
                "trf-2",
                "ben-1",
                "011780000012345678901234",
                new BigDecimal("100.00"),
                "Test",
                LocalDateTime.now(),
                TransferType.INSTANTANE
        ))
                .isInstanceOf(InvalidTransferDataException.class)
                .hasMessageContaining("100 DH");

        assertThatThrownBy(() -> new Transfer(
                "trf-3",
                "ben-1",
                "011780000012345678901234",
                new BigDecimal("50"),
                "Test",
                LocalDateTime.now(),
                TransferType.NORMAL
        ))
                .isInstanceOf(InvalidTransferDataException.class)
                .hasMessageContaining("100 DH");
    }

    @Test
    void shouldAllowValidTransitionsFromPending() {
        assertThatCode(() -> TransferStatus.PENDING.validateTransitionTo(TransferStatus.EXECUTED)).doesNotThrowAnyException();
        assertThatCode(() -> TransferStatus.PENDING.validateTransitionTo(TransferStatus.REJECTED)).doesNotThrowAnyException();
        assertThatCode(() -> TransferStatus.PENDING.validateTransitionTo(TransferStatus.CANCELED)).doesNotThrowAnyException();
    }

    @Test
    void shouldRejectTransitionsFromTerminalStates() {
        assertThatThrownBy(() -> TransferStatus.EXECUTED.validateTransitionTo(TransferStatus.CANCELED))
                .isInstanceOf(InvalidTransferStateTransitionException.class);
        assertThatThrownBy(() -> TransferStatus.REJECTED.validateTransitionTo(TransferStatus.EXECUTED))
                .isInstanceOf(InvalidTransferStateTransitionException.class);
        assertThatThrownBy(() -> TransferStatus.CANCELED.validateTransitionTo(TransferStatus.REJECTED))
                .isInstanceOf(InvalidTransferStateTransitionException.class);
        assertThatThrownBy(() -> TransferStatus.PENDING.validateTransitionTo(TransferStatus.PENDING))
                .isInstanceOf(InvalidTransferStateTransitionException.class);
    }
}
