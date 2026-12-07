package ma.enset.transferservice.projection;

import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.domain.TransferType;
import ma.enset.transferservice.dto.TransferResponse;
import ma.enset.transferservice.event.TransferCanceledEvent;
import ma.enset.transferservice.event.TransferCreatedEvent;
import ma.enset.transferservice.event.TransferExecutedEvent;
import ma.enset.transferservice.event.TransferRejectedEvent;
import ma.enset.transferservice.exception.TransferNotFoundException;
import ma.enset.transferservice.query.FindAllTransfersQuery;
import ma.enset.transferservice.query.FindTransferQuery;
import ma.enset.transferservice.query.FindTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.FindTransfersByStatusQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TransferProjectionTest {

    @Mock
    private TransferRepository repository;

    private TransferProjection projection;
    private final LocalDateTime now = LocalDateTime.of(2026, 12, 7, 10, 0);

    @BeforeEach
    void setUp() {
        projection = new TransferProjection(repository);
    }

    @Test
    void shouldPersistTransferOnCreatedEvent() {
        TransferCreatedEvent event = new TransferCreatedEvent(
                "trf-1", "ben-1", "011780000012345678901234",
                new BigDecimal("250.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );

        projection.on(event);

        ArgumentCaptor<TransferEntity> captor = ArgumentCaptor.forClass(TransferEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getEtat()).isEqualTo(TransferStatus.PENDING);
        assertThat(captor.getValue().getMontant()).isEqualByComparingTo("250.00");
    }

    @Test
    void shouldUpdateStatusOnExecutedRejectedAndCanceledEvents() {
        TransferEntity entity = new TransferEntity(
                "trf-1", "ben-1", "011780000012345678901234",
                new BigDecimal("250.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.PENDING
        );
        when(repository.findById("trf-1")).thenReturn(Optional.of(entity));

        projection.on(new TransferExecutedEvent("trf-1", TransferStatus.EXECUTED));
        assertThat(entity.getEtat()).isEqualTo(TransferStatus.EXECUTED);

        projection.on(new TransferRejectedEvent("trf-1", TransferStatus.REJECTED, "Plafond"));
        assertThat(entity.getEtat()).isEqualTo(TransferStatus.REJECTED);

        projection.on(new TransferCanceledEvent("trf-1", TransferStatus.CANCELED));
        assertThat(entity.getEtat()).isEqualTo(TransferStatus.CANCELED);
    }

    @Test
    void shouldQueryByIdStatusBeneficiaryAndAll() {
        TransferEntity entity = new TransferEntity(
                "trf-1", "ben-1", "011780000012345678901234",
                new BigDecimal("250.00"), "Loyer", now, TransferType.NORMAL, TransferStatus.EXECUTED
        );
        when(repository.findById("trf-1")).thenReturn(Optional.of(entity));
        when(repository.findAll()).thenReturn(List.of(entity));
        when(repository.findByEtat(TransferStatus.EXECUTED)).thenReturn(List.of(entity));
        when(repository.findByBeneficiaryId("ben-1")).thenReturn(List.of(entity));

        assertThat(projection.handle(new FindTransferQuery("trf-1")).getId()).isEqualTo("trf-1");
        assertThat(projection.handle(new FindAllTransfersQuery())).hasSize(1);
        assertThat(projection.handle(new FindTransfersByStatusQuery(TransferStatus.EXECUTED))).hasSize(1);
        assertThat(projection.handle(new FindTransfersByBeneficiaryQuery("ben-1"))).hasSize(1);
    }

    @Test
    void shouldThrowWhenTransferNotFound() {
        when(repository.findById("unknown")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> projection.handle(new FindTransferQuery("unknown")))
                .isInstanceOf(TransferNotFoundException.class);
    }
}
