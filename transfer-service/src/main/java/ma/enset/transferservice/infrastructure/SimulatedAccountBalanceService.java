package ma.enset.transferservice.infrastructure;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;

/**
 * Implémentation POC simulant la vérification du solde d'un compte source.
 */
@Service
public class SimulatedAccountBalanceService implements AccountBalanceService {

    private static final BigDecimal DEFAULT_SIMULATED_BALANCE = new BigDecimal("50000.00");

    @Override
    public boolean hasSufficientBalance(String ribSource, BigDecimal montant) {
        if (ribSource == null || montant == null) {
            return false;
        }
        String normalizedRib = ribSource.replaceAll("\\s+", "");
        BigDecimal simulatedBalance = simulateBankAccountBalanceLookup(normalizedRib);
        return simulatedBalance.compareTo(montant) >= 0;
    }

    /**
     * Méthode privée simulant l'interrogation du solde auprès d'un Core Banking System externe.
     * Les RIBs se terminant par "999" simulent un compte à solde nul (insuffisant).
     */
    private BigDecimal simulateBankAccountBalanceLookup(String normalizedRib) {
        if (normalizedRib.endsWith("999")) {
            return BigDecimal.ZERO;
        }
        return DEFAULT_SIMULATED_BALANCE;
    }
}
