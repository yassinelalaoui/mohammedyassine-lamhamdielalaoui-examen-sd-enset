package ma.enset.transferservice.exception;

public class TransferNotFoundException extends RuntimeException {
    public TransferNotFoundException(String id) {
        super("Virement introuvable avec l'identifiant : " + id);
    }
}
