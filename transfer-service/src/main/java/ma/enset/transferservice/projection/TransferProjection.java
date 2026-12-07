package ma.enset.transferservice.projection;

import lombok.RequiredArgsConstructor;
import ma.enset.transferservice.dto.TransferResponse;
import ma.enset.transferservice.event.TransferCanceledEvent;
import ma.enset.transferservice.event.TransferCreatedEvent;
import ma.enset.transferservice.event.TransferExecutedEvent;
import ma.enset.transferservice.event.TransferRejectedEvent;
import ma.enset.transferservice.exception.TransferNotFoundException;
import ma.enset.transferservice.query.FindAllTransfersQuery;
import ma.enset.transferservice.query.FindTransferQuery;
import ma.enset.transferservice.query.FindTransfersByBeneficiaryQuery;
import ma.enset.transferservice.query.FindTransfersByStatusQuery;
import org.axonframework.eventhandling.EventHandler;
import org.axonframework.queryhandling.QueryHandler;
import org.springframework.stereotype.Component;

import java.util.List;

@Component
@RequiredArgsConstructor
public class TransferProjection {

    private final TransferRepository repository;

    @EventHandler
    public void on(TransferCreatedEvent event) {
        TransferEntity entity = new TransferEntity(
                event.getId(),
                event.getBeneficiaryId(),
                event.getRibSource(),
                event.getMontant(),
                event.getDescription(),
                event.getDate(),
                event.getType(),
                event.getEtat()
        );
        repository.save(entity);
    }

    @EventHandler
    public void on(TransferExecutedEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(TransferRejectedEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @EventHandler
    public void on(TransferCanceledEvent event) {
        repository.findById(event.getId()).ifPresent(entity -> {
            entity.setEtat(event.getEtat());
            repository.save(entity);
        });
    }

    @QueryHandler
    public TransferResponse handle(FindTransferQuery query) {
        TransferEntity entity = repository.findById(query.getId())
                .orElseThrow(() -> new TransferNotFoundException(query.getId()));
        return toResponse(entity);
    }

    @QueryHandler
    public List<TransferResponse> handle(FindAllTransfersQuery query) {
        return repository.findAll().stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    @QueryHandler
    public List<TransferResponse> handle(FindTransfersByStatusQuery query) {
        return repository.findByEtat(query.getStatus()).stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    @QueryHandler
    public List<TransferResponse> handle(FindTransfersByBeneficiaryQuery query) {
        return repository.findByBeneficiaryId(query.getBeneficiaryId()).stream()
                .map(TransferProjection::toResponse)
                .toList();
    }

    private static TransferResponse toResponse(TransferEntity entity) {
        return new TransferResponse(
                entity.getId(),
                entity.getBeneficiaryId(),
                entity.getRibSource(),
                entity.getMontant(),
                entity.getDescription(),
                entity.getDate(),
                entity.getType(),
                entity.getEtat()
        );
    }
}
