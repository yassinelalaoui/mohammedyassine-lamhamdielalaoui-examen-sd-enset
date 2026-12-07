package ma.enset.transferservice.infrastructure;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class SimulatedAccountBalanceServiceTest {

    private SimulatedAccountBalanceService balanceService;

    @BeforeEach
    void setUp() {
        balanceService = new SimulatedAccountBalanceService();
    }

    @Test
    void shouldReturnTrueWhenBalanceIsSufficient() {
        assertThat(balanceService.hasSufficientBalance("011780000012345678901234", new BigDecimal("500.00"))).isTrue();
    }

    @Test
    void shouldReturnFalseWhenAmountExceedsSimulatedBalance() {
        assertThat(balanceService.hasSufficientBalance("011780000012345678901234", new BigDecimal("100000.00"))).isFalse();
    }

    @Test
    void shouldReturnFalseForZeroBalanceSimulatedAccount() {
        assertThat(balanceService.hasSufficientBalance("011780000012345678901999", new BigDecimal("150.00"))).isFalse();
    }
}
