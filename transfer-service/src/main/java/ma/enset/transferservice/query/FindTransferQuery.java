package ma.enset.transferservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
public class FindTransferQuery {
    private final String id;
    private final String clientId;
    private final String role;
    public FindTransferQuery(String id) { this(id, null, "CLIENT"); }
    public FindTransferQuery(String id, String clientId, String role) { this.id = id; this.clientId = clientId; this.role = role; }
    public String getClientId() { return clientId; }
    public String getRole() { return role; }
}
