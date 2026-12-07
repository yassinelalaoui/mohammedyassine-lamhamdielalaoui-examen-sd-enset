package ma.enset.chatbotservice.mcp;

import ma.enset.chatbotservice.client.BeneficiaryReadClient;
import ma.enset.chatbotservice.client.TransferReadClient;
import ma.enset.chatbotservice.dto.BeneficiarySummaryDto;
import ma.enset.chatbotservice.dto.TransferSummaryDto;
import ma.enset.chatbotservice.exception.ResourceNotFoundException;
import ma.enset.chatbotservice.exception.UpstreamServiceException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BankingMcpToolsTest {

    @Mock
    private BeneficiaryReadClient beneficiaryReadClient;

    @Mock
    private TransferReadClient transferReadClient;

    private BankingMcpTools tools;

    @BeforeEach
    void setUp() {
        tools = new BankingMcpTools(beneficiaryReadClient, transferReadClient);
    }

    @Test
    void shouldGetAllBeneficiaries() {
        List<BeneficiarySummaryDto> expected = List.of(
                new BeneficiarySummaryDto("b-1", "Alami", "Sara", "007780000012345678901234", "PHYSIQUE")
        );
        when(beneficiaryReadClient.getAllBeneficiaries()).thenReturn(expected);

        List<BeneficiarySummaryDto> result = tools.getAllBeneficiaries();

        assertThat(result).isEqualTo(expected);
        verify(beneficiaryReadClient).getAllBeneficiaries();
    }

    @Test
    void shouldGetBeneficiaryById() {
        BeneficiarySummaryDto expected = new BeneficiarySummaryDto(
                "b-1", "Alami", "Sara", "007780000012345678901234", "PHYSIQUE"
        );
        when(beneficiaryReadClient.getBeneficiaryById("b-1")).thenReturn(expected);

        BeneficiarySummaryDto result = tools.getBeneficiaryById(" b-1 ");

        assertThat(result).isEqualTo(expected);
        verify(beneficiaryReadClient).getBeneficiaryById("b-1");
    }

    @Test
    void shouldRejectBlankBeneficiaryId() {
        assertThatThrownBy(() -> tools.getBeneficiaryById("  "))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("obligatoire");
    }

    @Test
    void shouldGetAllTransfers() {
        List<TransferSummaryDto> expected = List.of(
                new TransferSummaryDto(
                        "t-1", "b-1", "007780000099999999999999",
                        new BigDecimal("500.00"), "Loyer", LocalDateTime.of(2026, 12, 7, 10, 0),
                        "NORMAL", "EXECUTED"
                )
        );
        when(transferReadClient.getAllTransfers()).thenReturn(expected);

        List<TransferSummaryDto> result = tools.getAllTransfers();

        assertThat(result).isEqualTo(expected);
        verify(transferReadClient).getAllTransfers();
    }

    @Test
    void shouldGetTransferById() {
        TransferSummaryDto expected = new TransferSummaryDto(
                "t-1", "b-1", "007780000099999999999999",
                new BigDecimal("500.00"), "Loyer", LocalDateTime.of(2026, 12, 7, 10, 0),
                "NORMAL", "PENDING"
        );
        when(transferReadClient.getTransferById("t-1")).thenReturn(expected);

        TransferSummaryDto result = tools.getTransferById("t-1");

        assertThat(result).isEqualTo(expected);
        verify(transferReadClient).getTransferById("t-1");
    }

    @Test
    void shouldNormalizeAndGetTransfersByStatus() {
        List<TransferSummaryDto> expected = List.of();
        when(transferReadClient.getTransfersByStatus("EXECUTED")).thenReturn(expected);

        List<TransferSummaryDto> result = tools.getTransfersByStatus(" executed ");

        assertThat(result).isEmpty();
        verify(transferReadClient).getTransfersByStatus("EXECUTED");
    }

    @Test
    void shouldRejectInvalidTransferStatus() {
        assertThatThrownBy(() -> tools.getTransfersByStatus("UNKNOWN"))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("Statut de virement invalide");
    }

    @Test
    void shouldGetTransfersByBeneficiary() {
        List<TransferSummaryDto> expected = List.of(
                new TransferSummaryDto(
                        "t-2", "b-42", "007780000099999999999999",
                        new BigDecimal("1200.00"), "Facture", LocalDateTime.of(2026, 12, 7, 11, 0),
                        "INSTANT", "EXECUTED"
                )
        );
        when(transferReadClient.getTransfersByBeneficiary("b-42")).thenReturn(expected);

        List<TransferSummaryDto> result = tools.getTransfersByBeneficiary("b-42");

        assertThat(result).isEqualTo(expected);
        verify(transferReadClient).getTransfersByBeneficiary("b-42");
    }

    @Test
    void shouldPropagateResourceNotFoundException() {
        when(beneficiaryReadClient.getBeneficiaryById("missing"))
                .thenThrow(new ResourceNotFoundException("Bénéficiaire introuvable"));

        assertThatThrownBy(() -> tools.getBeneficiaryById("missing"))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void shouldPropagateUpstreamServiceException() {
        when(transferReadClient.getAllTransfers())
                .thenThrow(new UpstreamServiceException("Service indisponible"));

        assertThatThrownBy(() -> tools.getAllTransfers())
                .isInstanceOf(UpstreamServiceException.class);
    }
}
