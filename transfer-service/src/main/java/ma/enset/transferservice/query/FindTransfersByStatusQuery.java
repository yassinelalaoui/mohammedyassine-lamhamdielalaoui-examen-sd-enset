package ma.enset.transferservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.transferservice.domain.TransferStatus;

@Getter
public class FindTransfersByStatusQuery {
    private final TransferStatus status;
    private final String clientId;
    private final String role;
    public FindTransfersByStatusQuery(TransferStatus status) { this(status, null, "CLIENT"); }
    public FindTransfersByStatusQuery(TransferStatus status, String clientId, String role) { this.status = status; this.clientId = clientId; this.role = role; }
    public String getClientId() { return clientId; }
    public String getRole() { return role; }
}
