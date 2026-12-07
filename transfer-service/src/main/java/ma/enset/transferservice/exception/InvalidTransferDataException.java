package ma.enset.transferservice.exception;

public class InvalidTransferDataException extends RuntimeException {
    public InvalidTransferDataException(String message) {
        super(message);
    }
}
