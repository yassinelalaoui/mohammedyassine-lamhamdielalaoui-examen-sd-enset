package ma.enset.transferservice.infrastructure;

import java.math.BigDecimal;

/**
 * Contrat de vérification du solde du compte source.
 * Isolé derrière une interface afin de pouvoir remplacer la simulation POC
 * par un véritable service bancaire externe.
 */
public interface AccountBalanceService {

    boolean hasSufficientBalance(String ribSource, BigDecimal montant);
}
