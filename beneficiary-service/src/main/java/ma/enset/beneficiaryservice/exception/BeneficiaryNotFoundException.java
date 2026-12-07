package ma.enset.beneficiaryservice.exception;

public class BeneficiaryNotFoundException extends RuntimeException {
    public BeneficiaryNotFoundException(String id) {
        super("Bénéficiaire introuvable avec l'identifiant : " + id);
    }
}
