package ma.enset.transferservice.exception;

public class BeneficiaryNotFoundException extends RuntimeException {
    public BeneficiaryNotFoundException(String beneficiaryId) {
        super("Le bénéficiaire '" + beneficiaryId + "' n'existe pas.");
    }
}
