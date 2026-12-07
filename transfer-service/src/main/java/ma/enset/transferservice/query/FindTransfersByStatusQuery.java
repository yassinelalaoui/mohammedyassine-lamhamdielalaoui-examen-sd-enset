package ma.enset.transferservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;
import ma.enset.transferservice.domain.TransferStatus;

@Getter
@AllArgsConstructor
public class FindTransfersByStatusQuery {
    private final TransferStatus status;
}
