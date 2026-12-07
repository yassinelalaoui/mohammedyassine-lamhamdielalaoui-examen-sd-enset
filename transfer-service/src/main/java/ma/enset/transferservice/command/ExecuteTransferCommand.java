package ma.enset.transferservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
public class ExecuteTransferCommand {

    @TargetAggregateIdentifier
    private final String id;
    private final String clientId;
    private final String role;

    public ExecuteTransferCommand(String id) { this(id, null, null); }
    public ExecuteTransferCommand(String id, String clientId, String role) {
        this.id = id; this.clientId = clientId; this.role = role;
    }
}
