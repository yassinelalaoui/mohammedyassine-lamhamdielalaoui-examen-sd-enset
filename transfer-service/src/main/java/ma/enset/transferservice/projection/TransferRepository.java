package ma.enset.transferservice.projection;

import ma.enset.transferservice.domain.TransferStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TransferRepository extends JpaRepository<TransferEntity, String> {

    List<TransferEntity> findByEtat(TransferStatus etat);

    List<TransferEntity> findByBeneficiaryId(String beneficiaryId);
}
