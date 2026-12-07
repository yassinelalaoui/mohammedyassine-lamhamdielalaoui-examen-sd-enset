package ma.enset.beneficiaryservice.projection;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import ma.enset.beneficiaryservice.domain.BeneficiaryType;

@Entity
@Table(name = "beneficiaries")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class BeneficiaryEntity {

    @Id
    private String id;

    @Column(nullable = false)
    private String nom;

    @Column(nullable = false)
    private String prenom;

    @Column(nullable = false, length = 24)
    private String rib;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private BeneficiaryType typePersonne;
    // Nullable for projections created before ownership was introduced.
    @Column
    private String clientId;
}
