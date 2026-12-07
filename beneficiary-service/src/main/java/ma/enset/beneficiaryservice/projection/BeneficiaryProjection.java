package ma.enset.beneficiaryservice.projection;

import lombok.RequiredArgsConstructor;
import ma.enset.beneficiaryservice.dto.BeneficiaryResponse;
import ma.enset.beneficiaryservice.event.BeneficiaryCreatedEvent;
import ma.enset.beneficiaryservice.exception.BeneficiaryNotFoundException;
import ma.enset.beneficiaryservice.query.FindAllBeneficiariesQuery;
import ma.enset.beneficiaryservice.query.FindBeneficiaryQuery;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class BeneficiaryProjection {

    private final BeneficiaryRepository repository;

    @EventHandler
    public void on(BeneficiaryCreatedEvent event) {
        BeneficiaryEntity entity = new BeneficiaryEntity(
                event.getId(),
                event.getNom(),
                event.getPrenom(),
                event.getRib(),
                event.getTypePersonne()
        );
        repository.save(entity);
    }

    @QueryHandler
    public BeneficiaryResponse handle(FindBeneficiaryQuery query) {
        BeneficiaryEntity entity = repository.findById(query.getId())
                .orElseThrow(() -> new BeneficiaryNotFoundException(query.getId()));
        return toResponse(entity);
    }

    @QueryHandler
    public List<BeneficiaryResponse> handle(FindAllBeneficiariesQuery query) {
        return repository.findAll()
                .stream()
                .map(BeneficiaryProjection::toResponse)
                .toList();
    }

    private static BeneficiaryResponse toResponse(BeneficiaryEntity entity) {
        return new BeneficiaryResponse(
                entity.getId(),
                entity.getNom(),
                entity.getPrenom(),
                entity.getRib(),
                entity.getTypePersonne()
        );
    }
}
