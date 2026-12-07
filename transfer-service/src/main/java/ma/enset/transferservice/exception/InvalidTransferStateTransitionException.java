package ma.enset.transferservice.exception;

public class InvalidTransferStateTransitionException extends RuntimeException {
    public InvalidTransferStateTransitionException(String message) {
        super(message);
    }
}
