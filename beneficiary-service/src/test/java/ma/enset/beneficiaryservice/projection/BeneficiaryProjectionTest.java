package ma.enset.beneficiaryservice.projection;

import ma.enset.beneficiaryservice.domain.BeneficiaryType;
import ma.enset.beneficiaryservice.dto.BeneficiaryResponse;
import ma.enset.beneficiaryservice.event.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.exception.BeneficiaryNotFoundException;
import ma.enset.beneficiaryservice.query.FindAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.FindBeneficiaryQuery;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BeneficiaryProjectionTest {

    @Mock
    private BeneficiaryRepository repository;

    private BeneficiaryProjection projection;

    @BeforeEach
    void setUp() {
        projection = new BeneficiaryProjection(repository);
    }

    @Test
    void shouldPersistEntityOnBeneficiaryCreatedEvent() {
        BeneficiaryCreatedEvent event = new BeneficiaryCreatedEvent(
                "ben-1",
                "Alami",
                "Yassine",
                "011780000012345678901234",
                BeneficiaryType.PHYSIQUE,
                "client-1"
        );

        projection.on(event);

        ArgumentCaptor<BeneficiaryEntity> captor = ArgumentCaptor.forClass(BeneficiaryEntity.class);
        verify(repository).save(captor.capture());
        BeneficiaryEntity saved = captor.getValue();
        assertThat(saved.getId()).isEqualTo("ben-1");
        assertThat(saved.getNom()).isEqualTo("Alami");
        assertThat(saved.getRib()).isEqualTo("011780000012345678901234");
        assertThat(saved.getClientId()).isEqualTo("client-1");
    }

    @Test
    void shouldReturnBeneficiaryById() {
        when(repository.findByIdAndClientId("ben-1", "client-1")).thenReturn(Optional.of(
                new BeneficiaryEntity("ben-1", "Alami", "Yassine", "011780000012345678901234", BeneficiaryType.PHYSIQUE, "client-1")
        ));

        BeneficiaryResponse response = projection.handle(new FindBeneficiaryQuery("ben-1", "client-1"));

        assertThat(response.getId()).isEqualTo("ben-1");
        assertThat(response.getNom()).isEqualTo("Alami");
    }

    @Test
    void shouldThrowWhenBeneficiaryNotFound() {
        when(repository.findByIdAndClientId("unknown", "client-1")).thenReturn(Optional.empty());

        assertThatThrownBy(() -> projection.handle(new FindBeneficiaryQuery("unknown", "client-1")))
                .isInstanceOf(BeneficiaryNotFoundException.class);
    }

    @Test
    void shouldReturnAllBeneficiaries() {
        when(repository.findByClientId("client-1")).thenReturn(List.of(
                new BeneficiaryEntity("ben-1", "Alami", "Yassine", "011780000012345678901234", BeneficiaryType.PHYSIQUE, "client-1"),
                new BeneficiaryEntity("ben-2", "ENSET SARL", "", "007780000012345678901234", BeneficiaryType.MORALE, "client-1")
        ));

        List<BeneficiaryResponse> result = projection.handle(new FindAllBeneficiariesQuery("client-1"));

        assertThat(result).hasSize(2);
    }

    @Test
    void shouldKeepLegacyEventUnassignedAndHiddenFromClients() {
        BeneficiaryCreatedEvent legacy = new BeneficiaryCreatedEvent(
                "legacy-1", "Legacy", "User", "011780000012345678901234", BeneficiaryType.PHYSIQUE, null);
        projection.on(legacy);
        ArgumentCaptor<BeneficiaryEntity> captor = ArgumentCaptor.forClass(BeneficiaryEntity.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getClientId()).isNull();
        when(repository.findByIdAndClientId("legacy-1", "client-1")).thenReturn(Optional.empty());
        assertThatThrownBy(() -> projection.handle(new FindBeneficiaryQuery("legacy-1", "client-1")))
                .isInstanceOf(BeneficiaryNotFoundException.class);
    }
}
