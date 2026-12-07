package ma.enset.transferservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
public class RejectTransferCommand {

    @TargetAggregateIdentifier
    private final String id;
    private final String reason;
    private final String clientId;
    private final String role;

    public RejectTransferCommand(String id, String reason) { this(id, reason, null, null); }
    public RejectTransferCommand(String id, String reason, String clientId, String role) {
        this.id = id; this.reason = reason; this.clientId = clientId; this.role = role;
    }
}
