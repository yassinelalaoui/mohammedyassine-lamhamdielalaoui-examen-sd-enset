package ma.enset.transferservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.transferservice.domain.TransferType;

import java.math.BigDecimal;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateTransferRequest {

    @NotBlank(message = "L'identifiant du bénéficiaire est obligatoire.")
    private String beneficiaryId;

    @NotBlank(message = "Le RIB source est obligatoire.")
    private String ribSource;

    @NotNull(message = "Le montant est obligatoire.")
    private BigDecimal montant;

    private String description;

    @NotNull(message = "Le type de virement (NORMAL ou INSTANTANE) est obligatoire.")
    private TransferType type;
}
