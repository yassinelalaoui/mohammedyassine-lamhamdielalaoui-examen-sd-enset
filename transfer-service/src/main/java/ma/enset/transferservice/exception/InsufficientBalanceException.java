package ma.enset.transferservice.exception;

public class InsufficientBalanceException extends RuntimeException {
    public InsufficientBalanceException(String ribSource) {
        super("Solde insuffisant sur le compte source : " + ribSource);
    }
}
