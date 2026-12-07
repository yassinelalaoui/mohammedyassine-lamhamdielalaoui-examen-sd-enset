package ma.enset.transferservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FindTransfersByBeneficiaryQuery {
    private final String beneficiaryId;
}
