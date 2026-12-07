package ma.enset.transferservice.projection;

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
import ma.enset.transferservice.domain.TransferStatus;
import ma.enset.transferservice.domain.TransferType;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "transfers")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class TransferEntity {

    public TransferEntity(String id, String beneficiaryId, String ribSource, BigDecimal montant,
                          String description, LocalDateTime date, TransferType type, TransferStatus etat) {
        this(id, beneficiaryId, ribSource, montant, description, date, type, etat, null);
    }

    @Id
    private String id;

    @Column(nullable = false)
    private String beneficiaryId;

    @Column(nullable = false, length = 24)
    private String ribSource;

    @Column(nullable = false, precision = 19, scale = 2)
    private BigDecimal montant;

    private String description;

    @Column(nullable = false)
    private LocalDateTime date;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferType type;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransferStatus etat;

    @Column
    private String clientId;
}
