package ma.enset.transferservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class FindTransfersByBeneficiaryQuery {
    private final String beneficiaryId;
    private final String clientId;
    private final String role;
    public FindTransfersByBeneficiaryQuery(String beneficiaryId) { this(beneficiaryId, null, "CLIENT"); }
    public FindTransfersByBeneficiaryQuery(String beneficiaryId, String clientId, String role) { this.beneficiaryId = beneficiaryId; this.clientId = clientId; this.role = role; }
    public String getClientId() { return clientId; }
    public String getRole() { return role; }
}
