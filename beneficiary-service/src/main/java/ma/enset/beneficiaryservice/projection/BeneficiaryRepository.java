package ma.enset.beneficiaryservice.projection;

import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;

public interface BeneficiaryRepository extends JpaRepository<BeneficiaryEntity, String> {
    List<BeneficiaryEntity> findByClientId(String clientId);
    Optional<BeneficiaryEntity> findByIdAndClientId(String id, String clientId);
}
