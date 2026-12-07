package ma.enset.beneficiaryservice.query;

public class FindAllBeneficiariesQuery {
    private final String clientId;
    public FindAllBeneficiariesQuery(String clientId) { this.clientId = clientId; }
    public String getClientId() { return clientId; }
}
