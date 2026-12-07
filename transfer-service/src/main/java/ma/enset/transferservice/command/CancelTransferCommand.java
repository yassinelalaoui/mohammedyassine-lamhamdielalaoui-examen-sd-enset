package ma.enset.transferservice.command;

import lombok.AllArgsConstructor;
import lombok.Getter;
import org.axonframework.modelling.command.TargetAggregateIdentifier;

@Getter
@AllArgsConstructor
public class CancelTransferCommand {

    @TargetAggregateIdentifier
    private final String id;
}
