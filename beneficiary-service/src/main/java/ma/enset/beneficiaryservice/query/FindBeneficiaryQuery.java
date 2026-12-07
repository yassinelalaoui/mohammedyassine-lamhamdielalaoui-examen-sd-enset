package ma.enset.beneficiaryservice.query;

import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public class FindBeneficiaryQuery {
    private final String id;
    private final String clientId;
}
