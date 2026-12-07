package ma.enset.beneficiaryservice.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class CreateBeneficiaryRequest {

    @NotBlank(message = "Le nom (ou raison sociale) est obligatoire.")
    private String nom;

    private String prenom;

    @NotBlank(message = "Le RIB est obligatoire.")
    private String rib;

    @NotNull(message = "Le type de personne (PHYSIQUE ou MORALE) est obligatoire.")
    private BeneficiaryType typePersonne;
}
