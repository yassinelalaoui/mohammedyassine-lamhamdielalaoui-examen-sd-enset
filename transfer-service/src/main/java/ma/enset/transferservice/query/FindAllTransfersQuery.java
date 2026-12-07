package ma.enset.transferservice.query;

public class FindAllTransfersQuery {
    private final String clientId;
    private final String role;
    public FindAllTransfersQuery() { this(null, "CLIENT"); }
    public FindAllTransfersQuery(String clientId, String role) { this.clientId = clientId; this.role = role; }
    public String getClientId() { return clientId; }
    public String getRole() { return role; }
}
