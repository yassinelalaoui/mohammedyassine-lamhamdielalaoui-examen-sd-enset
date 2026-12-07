package ma.enset.transferservice.event;

import lombok.AllArgsConstructor;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import ma.enset.transferservice.domain.TransferStatus;

@Getter
@AllArgsConstructor
@EqualsAndHashCode
public class TransferExecutedEvent {

    private final String id;
    private final TransferStatus etat;
}
