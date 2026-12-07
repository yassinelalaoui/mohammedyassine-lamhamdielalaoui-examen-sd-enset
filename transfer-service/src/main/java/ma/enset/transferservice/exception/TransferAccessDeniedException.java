package ma.enset.transferservice.exception;

public class TransferAccessDeniedException extends RuntimeException {
    public TransferAccessDeniedException() { super("Accès interdit à ce virement."); }
}
