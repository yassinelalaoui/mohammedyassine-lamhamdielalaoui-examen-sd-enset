package ma.enset.transferservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class ExecuteTransferCommand {

    @TargetAggregateIdentifier
    private final String id;
}
